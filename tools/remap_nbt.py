#!/usr/bin/env python3
"""Rewrites 26.x structure templates (gzipped NBT) for an older target version.

Usage: remap_nbt.py SRC.nbt DST.nbt DATA_VERSION [old_id=new_id ...] [--print]

- block ids of the palette ("Name") are renamed with the old_id=new_id pairs;
- "DataVersion" is set to DATA_VERSION (the target version's, so the DataFixer does not run);
- --print only lists the palette.
Only the standard library is used; NBT is read and written as a tree of (type, value) pairs.
"""
import gzip
import struct
import sys

END, BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, BYTE_ARRAY, STRING, LIST, COMPOUND, INT_ARRAY, LONG_ARRAY = range(13)


class Reader:
    def __init__(self, data):
        self.data = data
        self.pos = 0

    def take(self, fmt):
        size = struct.calcsize(fmt)
        value = struct.unpack_from('>' + fmt, self.data, self.pos)
        self.pos += size
        return value[0] if len(value) == 1 else value

    def string(self):
        n = self.take('H')
        s = self.data[self.pos:self.pos + n].decode('utf-8')
        self.pos += n
        return s

    def payload(self, tag):
        if tag == BYTE:
            return self.take('b')
        if tag == SHORT:
            return self.take('h')
        if tag == INT:
            return self.take('i')
        if tag == LONG:
            return self.take('q')
        if tag == FLOAT:
            return self.take('f')
        if tag == DOUBLE:
            return self.take('d')
        if tag == BYTE_ARRAY:
            n = self.take('i')
            v = self.data[self.pos:self.pos + n]
            self.pos += n
            return v
        if tag == STRING:
            return self.string()
        if tag == LIST:
            sub = self.take('b')
            n = self.take('i')
            return (sub, [self.payload(sub) for _ in range(n)])
        if tag == COMPOUND:
            out = []
            while True:
                t = self.take('b')
                if t == END:
                    return out
                name = self.string()
                out.append((name, t, self.payload(t)))
        if tag == INT_ARRAY:
            n = self.take('i')
            return [self.take('i') for _ in range(n)]
        if tag == LONG_ARRAY:
            n = self.take('i')
            return [self.take('q') for _ in range(n)]
        raise ValueError('bad tag %d' % tag)


def write_payload(out, tag, value):
    if tag == BYTE:
        out += struct.pack('>b', value)
    elif tag == SHORT:
        out += struct.pack('>h', value)
    elif tag == INT:
        out += struct.pack('>i', value)
    elif tag == LONG:
        out += struct.pack('>q', value)
    elif tag == FLOAT:
        out += struct.pack('>f', value)
    elif tag == DOUBLE:
        out += struct.pack('>d', value)
    elif tag == BYTE_ARRAY:
        out += struct.pack('>i', len(value)) + value
    elif tag == STRING:
        b = value.encode('utf-8')
        out += struct.pack('>H', len(b)) + b
    elif tag == LIST:
        sub, items = value
        out += struct.pack('>bi', sub if items else (sub or END), len(items))
        for item in items:
            write_payload(out, sub, item)
    elif tag == COMPOUND:
        for name, t, v in value:
            out += struct.pack('>b', t)
            write_payload(out, STRING, name)
            write_payload(out, t, v)
        out += struct.pack('>b', END)
    elif tag == INT_ARRAY:
        out += struct.pack('>i', len(value)) + b''.join(struct.pack('>i', x) for x in value)
    elif tag == LONG_ARRAY:
        out += struct.pack('>i', len(value)) + b''.join(struct.pack('>q', x) for x in value)
    else:
        raise ValueError('bad tag %d' % tag)


def get(compound, key):
    for name, t, v in compound:
        if name == key:
            return t, v
    return None, None


def palettes(root):
    t, palette = get(root, 'palette')
    if palette is not None:
        yield palette[1]
    t, many = get(root, 'palettes')
    if many is not None:
        for p in many[1]:
            yield p[1]


def main(argv):
    src, dst = argv[1], argv[2]
    data = gzip.decompress(open(src, 'rb').read())
    reader = Reader(data)
    root_tag = reader.take('b')
    root_name = reader.string()
    root = reader.payload(root_tag)
    if '--print' in argv:
        for palette in palettes(root):
            for entry in palette:
                name = get(entry, 'Name')[1] or get(entry, 'id')[1]
                props = get(entry, 'Properties')[1] or get(entry, 'properties')[1] or []
                print(name, dict((n, v) for n, _, v in props))
        return
    data_version = int(argv[3])
    renames = dict(a.split('=', 1) for a in argv[4:] if '=' in a)
    for palette in palettes(root):
        for entry in palette:
            for j, (name, t, v) in enumerate(entry):
                # 26.x palette keys "id" / "properties" are "Name" / "Properties" before 26.1.
                name = {'id': 'Name', 'properties': 'Properties'}.get(name, name)
                if name == 'Name' and v in renames:
                    v = renames[v]
                entry[j] = (name, t, v)
    for j, (name, t, v) in enumerate(root):
        if name == 'DataVersion':
            root[j] = (name, t, data_version)
    out = bytearray()
    out += struct.pack('>b', root_tag)
    write_payload(out, STRING, root_name)
    write_payload(out, root_tag, root)
    with open(dst, 'wb') as f:
        f.write(gzip.compress(bytes(out)))


if __name__ == '__main__':
    main(sys.argv)
