import gzip
import struct
import sys


class Reader:
    def __init__(self, data):
        self.data = data
        self.offset = 0

    def take(self, size):
        value = self.data[self.offset:self.offset + size]
        self.offset += size
        return value

    def number(self, fmt):
        return struct.unpack(">" + fmt, self.take(struct.calcsize(fmt)))[0]

    def string(self):
        length = self.number("H")
        return self.take(length).decode("utf-8")


def read_payload(reader, tag_type):
    if tag_type == 1:
        return reader.number("b")
    if tag_type == 2:
        return reader.number("h")
    if tag_type == 3:
        return reader.number("i")
    if tag_type == 4:
        return reader.number("q")
    if tag_type == 5:
        return reader.number("f")
    if tag_type == 6:
        return reader.number("d")
    if tag_type == 7:
        return list(reader.take(reader.number("i")))
    if tag_type == 8:
        return reader.string()
    if tag_type == 9:
        item_type = reader.number("B")
        length = reader.number("i")
        return [read_payload(reader, item_type) for _ in range(length)]
    if tag_type == 10:
        result = {}
        while True:
            child_type = reader.number("B")
            if child_type == 0:
                return result
            name = reader.string()
            result[name] = read_payload(reader, child_type)
    if tag_type == 11:
        return [reader.number("i") for _ in range(reader.number("i"))]
    if tag_type == 12:
        return [reader.number("q") for _ in range(reader.number("i"))]
    raise ValueError(f"Unsupported NBT type {tag_type}")


path = sys.argv[1]
with gzip.open(path, "rb") as handle:
    root_type = handle.read(1)[0]
    reader = Reader(handle.read())
    root_name = reader.string()
    root = read_payload(reader, root_type)

inventory = root.get("Inventory", [])
print("inventory_count=", len(inventory))
for entry in inventory:
    if entry.get("id") != "minecraft:air":
        print(entry.get("Slot"), entry.get("id"), entry.get("count", 1))

for key, value in root.items():
    if "curio" in key.lower() or "component" in key.lower():
        print("data_key=", key)
        print(value)
