import struct, sys
path = sys.argv[1]
data = open(path, 'rb').read()
print('bytes', len(data))
print('ftyp', data[4:12])
i = 0
found = []
while i < len(data) - 8:
    size = struct.unpack('>I', data[i:i+4])[0]
    typ = data[i+4:i+8]
    if typ in (b'moov', b'mvhd', b'trak', b'avc1', b'mp4a', b'mdia'):
        found.append(typ.decode('latin1'))
    if typ == b'mvhd':
        ver = data[i+8]
        if ver == 0:
            ts, dur = struct.unpack('>II', data[i+20:i+28])
        else:
            ts = struct.unpack('>I', data[i+28:i+32])[0]
            dur = struct.unpack('>Q', data[i+32:i+40])[0]
        print('duration_s', round(dur / ts, 2) if ts else 'unknown')
    if size <= 0:
        break
    i += size
print('boxes', ' '.join(found))
print('has_h264', b'avc1' in data)
print('has_aac', b'mp4a' in data)
