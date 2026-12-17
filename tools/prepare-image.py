"""Relocate Ludashi ImageFS for WinX without changing ELF offsets or archive layout."""
import hashlib
import mmap
import os
from pathlib import Path
import subprocess
import tarfile
import tempfile
import sys
import shutil

assets = Path(__file__).resolve().parents[1] / "app/src/main/assets"
old, new = b"com.winlator.cmod", b"io.shio.winx.luda"
assert len(old) == len(new)
original = "7838756e6a05c91afff68f4bf12aa2780f815877753f8dd354e203e99b9caf8a"
relocated = "91049bb7a02ca3828e99b0c12630182f0a44394ed66f81459337eccfb96e37c4"

def sha(path):
    h = hashlib.sha256()
    with path.open("rb") as f:
        for data in iter(lambda: f.read(1024*1024), b""):
            h.update(data)
    return h.hexdigest()

def relocate(source, dest, tmp):
    raw = tmp / "uncompressed.tar"
    subprocess.run(["zstd","-qd","-f",str(source),"-o",str(raw)], check=True)
    with raw.open("r+b") as f, mmap.mmap(f.fileno(), 0) as mem:
        with tarfile.open(raw, "r:") as archive:
            members = archive.getmembers()
        pos = mem.find(old)
        while pos >= 0:
            mem[pos:pos+len(old)] = new
            pos = mem.find(old, pos+len(new))
        for member in members:
            for at in range(member.offset, member.offset_data, 512):
                header = mem[at:at+512]
                if header[257:262] == b"ustar" and new in header:
                    mem[at+148:at+156] = b" "*8
                    mem[at+148:at+156] = b"%06o\0 " % sum(mem[at:at+512])
        mem.flush()
    with tarfile.open(raw, "r:") as verify:
        assert len(verify.getmembers()) == len(members)
    output = tmp / "relocated.zst"
    subprocess.run(["zstd","-q","-T3","-8","-f",str(raw),"-o",str(output)], check=True)
    os.replace(output, dest)

def main():
    target = assets / "imagefs.tar.zst"
    with tempfile.TemporaryDirectory(dir=assets.parent) as temp:
        tmp = Path(temp)
        if "--small" in sys.argv:
            for name in ["box64/box64-0.4.5.tzst","pulseaudio.tzst","graphics_driver/wrapper.tzst"]:
                relocate(assets/name, assets/name, tmp)
            return
        source = target
        if not source.exists():
            source = tmp / "original.zst"
            with source.open("wb") as f:
                for n in ["00", "01"]:
                    url = "https://raw.githubusercontent.com/Other-backup/winlator-imagefs-v2/6a08be6ea2d142c7739707a1aa5bbe1fac2c4c75/imagefs.tar.zst." + n
                    part = tmp / n
                    subprocess.run(["curl","-fsSL","--retry","3",url,"-o",str(part)], check=True)
                    with part.open("rb") as data:
                        shutil.copyfileobj(data,f)
        value = sha(source)
        if value == relocated:
            return
        if value != original:
            raise ValueError("Unrecognized ImageFS. Move the existing archive aside and retry.")
        relocate(source, target, tmp)
        print("WinX ImageFS SHA-256:", sha(target))

if __name__ == "__main__":
    main()
