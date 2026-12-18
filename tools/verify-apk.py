"""Check the actual payload, including references to the two external packs."""
from hashlib import sha256
from pathlib import Path
from zipfile import ZipFile
import sys

assets = Path(__file__).resolve().parents[1] / "app/src/main/assets"
packs = {
    "imagefs.tar.zst": "98b032b37aa66a82916ab09cfc01e38f1af9737e9fa6202ab94054577218e9c0",
    "proton-11.0-7-arm64ec.tar.zst": "1ef0bb9efceb2278933b3fa2bfd374999b0d9a7c74045b67b9af8a9b5260f734",
}
expected = {}
for name in ("fexcore/fexcore-2611.tzst", "box64/box64-0.4.5.tzst", "graphics_driver/wrapper.tzst",
             "graphics_driver/adrenotools-turnip27.0.0.tzst", "pulseaudio.tzst"):
    expected[name] = sha256((assets/name).read_bytes()).hexdigest()

with ZipFile(sys.argv[1]) as apk:
    names = apk.namelist()
    for wrapper in ["dxwrapper/vkd3d-2.14.1", "dxwrapper/dxvk-2.3.1",
                    "dxwrapper/dxvk-1.10.3", "ddrawrapper/cnc-ddraw"]:
        assert "assets/" + wrapper + ".tzst" in names, wrapper
    assert apk.testzip() is None
    assert len(names) == len(set(names))
    assert not any(n.lower().endswith((".p12", ".pfx", ".jks", ".keystore", ".pass", "password.txt")) for n in names)
    assert {n.split("/")[1] for n in names if n.startswith("lib/") and n.endswith(".so")} == {"arm64-v8a"}
    for lib in ("winlator", "ludashix11", "vulkan_renderer"):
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
    for file, digest in packs.items():
        assert "assets/" + file not in names
        assert any(digest.encode() in data for data in dex)
    assert not any(n.startswith("assets/ludashisteam/") or n.endswith("/libludashisteam.so") for n in names)
    for marker in (b"winx_direct", b"winx_file", b"openWinXFiles", b"markTouch", b"winx.mode.", b"winxLocal", b"d3d12.dll", b"cnc-ddraw"):
        assert any(marker in data for data in dex), marker
    print("WinX ARM64 package OK: CRC, libraries, runtime hashes, WinX controls")
