#!/bin/sh
# CLANG_BIN contains clang and lld. MINGW contains the MinGW-w64 target sysroots.
set -eu
cd "$(dirname "$0")/../.."
out=app/src/main/assets/winx
mkdir -p "$out"
for bits in 32 64; do
    case "$bits" in
        32) arch=i686; entry=_entry ;;
        64) arch=x86_64; entry=entry ;;
    esac
    "$CLANG_BIN/clang" --target="$arch-w64-windows-gnu" --sysroot="$MINGW/$arch-w64-mingw32" \
        -Oz -fno-stack-protector -ffreestanding -nostdlib -fuse-ld=lld -mwindows \
        -Wl,--entry,"$entry",--no-insert-timestamp -s -o "$out/WinXCheck$bits.exe" \
        tools/winx-check/check.c -luser32 -lgdi32 -lwinmm -lkernel32
done
