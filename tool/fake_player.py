import socket
import struct
import sys
import time
import uuid
import zlib


HOST = "127.0.0.1"
PORT = 25565
PROTOCOL = 767
NAME = sys.argv[1] if len(sys.argv) > 1 else "FakeJoinTest"


def varint(value: int) -> bytes:
    value &= 0xFFFFFFFF
    result = bytearray()
    while True:
        current = value & 0x7F
        value >>= 7
        if value:
            result.append(current | 0x80)
        else:
            result.append(current)
            return bytes(result)


def read_varint_socket(sock: socket.socket) -> int:
    value = 0
    position = 0
    while True:
        raw = sock.recv(1)
        if not raw:
            raise EOFError
        current = raw[0]
        value |= (current & 0x7F) << position
        if not current & 0x80:
            return value
        position += 7


def read_varint(data: bytes, offset: int) -> tuple[int, int]:
    value = 0
    position = 0
    while True:
        current = data[offset]
        offset += 1
        value |= (current & 0x7F) << position
        if not current & 0x80:
            return value, offset
        position += 7


def string(value: str) -> bytes:
    encoded = value.encode("utf-8")
    return varint(len(encoded)) + encoded


sock = socket.create_connection((HOST, PORT), timeout=15)
sock.settimeout(30)

host = string(HOST) + struct.pack(">H", PORT) + varint(2)
handshake = varint(0) + varint(PROTOCOL) + host
sock.sendall(varint(len(handshake)) + handshake)

login = varint(0) + string(NAME) + uuid.uuid4().bytes
sock.sendall(varint(len(login)) + login)

compression = False
compression_threshold = -1
logged_in = False
play = False
channels_registered = False


def send_packet(payload: bytes) -> None:
    if compression:
        if len(payload) >= compression_threshold:
            body = varint(len(payload)) + zlib.compress(payload)
        else:
            body = varint(0) + payload
    else:
        body = payload
    sock.sendall(varint(len(body)) + body)


def recv_packet() -> bytes:
    length = read_varint_socket(sock)
    data = b""
    while len(data) < length:
        chunk = sock.recv(length - len(data))
        if not chunk:
            raise EOFError
        data += chunk
    if compression:
        uncompressed, offset = read_varint(data, 0)
        if uncompressed:
            return zlib.decompress(data[offset:])
        return data[offset:]
    return data


print(f"connecting as {NAME}", flush=True)
deadline = time.time() + 90
while time.time() < deadline:
    packet = recv_packet()
    packet_id, offset = read_varint(packet, 0)
    body = packet[offset:]
    print(f"state={'play' if play else 'config' if logged_in else 'login'} id=0x{packet_id:02X} size={len(body)}", flush=True)

    if not logged_in:
        if packet_id == 0x03:
            compression = True
            compression_threshold, _ = read_varint(body, 0)
            print(f"compression enabled threshold={compression_threshold}", flush=True)
        elif packet_id == 0x02:
            logged_in = True
            send_packet(varint(0x03))
        elif packet_id == 0x00:
            print(f"login disconnect: {body[:200]!r}", flush=True)
            break
        continue

    if not play:
        if not channels_registered:
            send_packet(varint(0x02) + string("minecraft:register") + b"gemini:entity_sync\x00")
            channels_registered = True
        if packet_id == 0x00:
            client_info = (
                varint(0x00)
                + string("en_us")
                + bytes([8])
                + varint(0)
                + b"\x01"
                + bytes([0x7F])
                + varint(1)
                + b"\x00"
                + b"\x01"
                + varint(0)
            )
            send_packet(client_info)
        elif packet_id == 0x04 and len(body) >= 8:
            send_packet(varint(0x04) + body[:8])
        elif packet_id == 0x05 and len(body) >= 4:
            send_packet(varint(0x05) + body[:4])
        elif packet_id == 0x0E:
            send_packet(varint(0x07) + body)
        elif packet_id == 0x03:
            send_packet(varint(0x03))
            play = True
            print("play state reached", flush=True)
        continue

    time.sleep(0.05)

print("holding connection", flush=True)
time.sleep(60)
