"""Check the actual payload, including the two large downloads omitted from Git."""
from hashlib import sha256
from pathlib import Path
from zipfile import ZipFile
import sys

assets = Path(__file__).resolve().parents[1] / "app/src/main/assets"
expected = {
    "imagefs.tar.zst": "91049bb7a02ca3828e99b0c12630182f0a44394ed66f81459337eccfb96e37c4",
    "proton-11.0-7-arm64ec.tar.zst": "1ef0bb9efceb2278933b3fa2bfd374999b0d9a7c74045b67b9af8a9b5260f734",
}
for name in ("fexcore/fexcore-2611.tzst", "box64/box64-0.4.5.tzst", "graphics_driver/wrapper.tzst",
             "graphics_driver/adrenotools-turnip27.0.0.tzst", "pulseaudio.tzst"):
    expected[name] = sha256((assets/name).read_bytes()).hexdigest()

with ZipFile(sys.argv[1]) as apk:
    names = apk.namelist()
    assert apk.testzip() is None
    assert len(names) == len(set(names))
    assert not any(n.lower().endswith((".p12", ".pfx", ".jks", ".keystore", ".pass", "password.txt")) for n in names)
    assert {n.split("/")[1] for n in names if n.startswith("lib/") and n.endswith(".so")} == {"arm64-v8a"}
    for lib in ("winlator", "ludashix11", "vulkan_renderer", "ludashisteam"):
        data = apk.read("lib/arm64-v8a/lib" + lib + ".so")
        assert data[:5] == b"\x7fELF\x02" and data[18:20] == b"\xb7\0", lib
        if lib == "winlator":
            assert b"libludashisteam.so" not in data
    for name, checksum in expected.items():
        h = sha256()
        with apk.open("assets/" + name) as f:
            for block in iter(lambda: f.read(1024 * 1024), b""):
                h.update(block)
        assert h.hexdigest() == checksum, (name, h.hexdigest())
    dex = [apk.read(n) for n in names if n.endswith(".dex")]
    for marker in (b"winx_direct", b"winx_file", b"openWinXFiles", b"markTouch"):
        assert any(marker in data for data in dex), marker
    print("WinX ARM64 package OK: CRC, libraries, runtime hashes, WinX controls")
