import struct, sys, zipfile, shutil, os

def parse(b):
    # returns string pool list and offset info
    assert struct.unpack_from('<H', b, 0)[0] == 0x0003
    hsize, total = struct.unpack_from('<HI', b, 2)
    off = hsize
    strings = None
    sp_off = None
    while off < total:
        ctype, chsize, csize = struct.unpack_from('<HHI', b, off)
        if ctype == 0x0001:  # string pool
            sp_off = off
            cnt, style_cnt, flags, str_start, style_start = struct.unpack_from('<IIIII', b, off + 8)
            utf8 = (flags & (1 << 8)) != 0
            offsets = list(struct.unpack_from('<%dI' % cnt, b, off + chsize))
            base = off + str_start
            out = []
            for i in range(cnt):
                p = base + offsets[i]
                if utf8:
                    # u16len, u8len, bytes, 0
                    l = b[p]; p += 1
                    if l & 0x80: p += 1
                    l2 = b[p]; p += 1
                    if l2 & 0x80:
                        l2 = ((l2 & 0x7f) << 8) | b[p]; p += 1
                    out.append(b[p:p+l2].decode('utf-8', 'replace'))
                else:
                    l = struct.unpack_from('<H', b, p)[0]; p += 2
                    if l & 0x8000:
                        l2 = struct.unpack_from('<H', b, p)[0]; p += 2
                        l = ((l & 0x7fff) << 16) | l2
                    out.append(b[p:p+l*2].decode('utf-16-le', 'replace'))
            strings = out
            return b, off, chsize, csize, strings, utf8, base, offsets
        off += csize
    raise SystemExit('no string pool')

def patch(path_in, path_out, vcode, vname):
    zin = zipfile.ZipFile(path_in)
    data = bytearray(zin.read('AndroidManifest.xml'))
    b, sp_off, chsize, csize, strings, utf8, base, offsets = parse(data)

    # 1) versionName string in the pool ("4.0" -> "4.1", same length)
    idx = strings.index(vname[0])
    p = base + offsets[idx]
    if utf8:
        l = data[p]; p += 1
        if l & 0x80: p += 1
        l2 = data[p]; p += 1
        if l2 & 0x80:
            l2 = ((l2 & 0x7f) << 8) | data[p]; p += 1
        assert l2 == len(vname[0].encode()), (l2, vname[0])
        data[p:p+l2] = vname[1].encode()
    else:
        l = struct.unpack_from('<H', data, p)[0]; p += 2
        if l & 0x8000: p += 2
        assert l == len(vname[0])
        data[p:p+l*2] = vname[1].encode('utf-16-le')

    # 2) versionCode int attribute on <manifest>
    off = sp_off + csize
    total = struct.unpack_from('<I', data, 4)[0]
    done = False
    while off < total and not done:
        ctype, chsize, csize2 = struct.unpack_from('<HHI', data, off)
        if ctype == 0x0102:  # START_ELEMENT
            ns, name = struct.unpack_from('<iI', data, off + 16)
            attr_start, attr_size, attr_count = struct.unpack_from('<HHH', data, off + 24)
            if strings[name] == 'manifest':
                aoff = off + 16 + attr_start
                for i in range(attr_count):
                    a = aoff + i * attr_size
                    ans, aname, araw, vsize, res0, dtype, adata = struct.unpack_from('<iIIHBBI', data, a)
                    nm = strings[aname]
                    if nm == 'versionCode':
                        struct.pack_into('<I', data, a + 8, 0xFFFFFFFF)  # rawValue: none
                        struct.pack_into('<H', data, a + 12, 8)          # size of Res_value
                        struct.pack_into('<B', data, a + 14, 0)          # res0
                        struct.pack_into('<B', data, a + 15, 0x10)       # TYPE_INT_DEC
                        struct.pack_into('<I', data, a + 16, vcode)
                        done = True
                    elif nm == 'versionName':
                        pass
        off += csize2
    assert done, 'versionCode attribute not found'

    # rewrite zip with the patched manifest, everything else byte-identical
    zout = zipfile.ZipFile(path_out, 'w')
    for item in zin.infolist():
        if item.filename == 'AndroidManifest.xml':
            zout.writestr(item, bytes(data))
        else:
            zout.writestr(item, zin.read(item.filename))
    zout.close()
    print('patched', path_out)

if __name__ == '__main__':
    patch(sys.argv[1], sys.argv[2], int(sys.argv[3]), (sys.argv[4], sys.argv[5]))
