"""Remove debug sections only when program headers and every loadable byte still match."""
import hashlib, io, pathlib, struct, subprocess, sys, tarfile, tempfile
from pathlib import Path

source, destination, strip = sys.argv[1:]
assert hashlib.sha256(Path(source).read_bytes()).hexdigest() == "91049bb7a02ca3828e99b0c12630182f0a44394ed66f81459337eccfb96e37c4"

def safe(a, b):
    # Mask changes to section table location and counts only.
    if a[:40] != b[:40] or a[48:58] != b[48:58]:
        return False
    off, = struct.unpack_from('<Q', a, 32)
    size, count = struct.unpack_from('<HH', a, 54)
    if a[off:off+size*count] != b[off:off+size*count]:
        return False
    for i in range(count):
        _, _, pos, _, _, length = struct.unpack_from('<IIQQQQ', a, off+i*size)
        start, end = max(64,pos), pos+length
        if a[start:end] != b[start:end]:
            return False
    return True

saved = 0
with tempfile.TemporaryDirectory() as tmp:
    f = Path(tmp)/'elf'
    read = subprocess.Popen(['zstd','-dc',source],stdout=subprocess.PIPE)
    write = subprocess.Popen(['zstd','-q','-T3','-9','-o',destination],stdin=subprocess.PIPE)
    with tarfile.open(fileobj=read.stdout,mode='r|') as src, tarfile.open(fileobj=write.stdin,mode='w|',format=tarfile.GNU_FORMAT) as out:
        for entry in src:
            stream = src.extractfile(entry) if entry.isfile() else None
            if stream and entry.size > 512000:
                a = stream.read()
                if a.startswith(b'\x7fELF\x02\x01') and a[18:20]==b'\xb7\0' and b'.debug_info' in a:
                    f.write_bytes(a)
                    subprocess.run([strip,'--strip-debug','--keep-section=.debug_gdb_scripts',f],check=True)
                    b = f.read_bytes()
                    if len(b)<len(a) and safe(a,b):
                        print(entry.name,len(a)-len(b))
                        saved += len(a)-len(b)
                        a=b
                        entry.size=len(b)
                stream = io.BytesIO(a)
            out.addfile(entry, stream)
    read.stdout.read()
    write.stdin.close()
    assert read.wait()==0 and write.wait()==0
print("Saved",saved)
