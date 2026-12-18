package com.winlator.cmod.core;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Only infer graphics APIs from the executable's import table. Unknown files keep user settings. */
public enum GameMode {
    AUTO, CONTAINER, CLASSIC, OPENGL, DX11, DX12;

    public static String key(int container, File game) {
        return "winx.mode." + container + ":" + game.getAbsolutePath();
    }

    public static GameMode from(String name) {
        try { return valueOf(name); } catch (IllegalArgumentException e) { return AUTO; }
    }

    // Prefer the most specific drive, e.g. D: for Download inside F: for all shared storage.
    public static String windowsPath(String path, String home, Iterable<String[]> drives) {
        String base = home + "/.wine/drive_c";
        if (path.startsWith(base + "/")) return "C:" + path.substring(base.length()).replace('/', '\\');
        String letter = null;
        base = "";
        for (String[] drive : drives) {
            if (drive == null || drive.length < 2 || drive[0] == null || drive[1] == null) continue;
            String root = new File(drive[1]).getPath();
            if (root.length() > base.length() && path.startsWith(root + "/") && drive[0].matches("[A-Za-z]")) {
                letter = drive[0];
                base = root;
            }
        }
        return letter == null ? path : letter + ":" + path.substring(base.length()).replace('/', '\\');
    }

    public String apply(String wrapper, KeyValueSet config) {
        if (this == CONTAINER || this == AUTO) return wrapper;
        if (this == OPENGL) {
            config.put("renderer", "gl");
            return "wined3d";
        }
        config.put("version", this == CLASSIC ? "1.10.3" : "2.3.1");
        config.put("vkd3dVersion", this == DX12 ? "2.14.1" : "None");
        config.put("ddrawrapper", this == CLASSIC ? "cnc-ddraw" : "none");
        config.put("async", "0");
        config.put("asyncCache", "0");
        return "dxvk+vkd3d";
    }

    private static int word(RandomAccessFile f, long offset) throws IOException {
        f.seek(offset);
        return Short.reverseBytes(f.readShort()) & 65535;
    }

    private static long dword(RandomAccessFile f, long offset) throws IOException {
        f.seek(offset);
        return Integer.reverseBytes(f.readInt()) & 0xffffffffL;
    }

    private static long offset(long[][] sections, long rva, int bytes) throws IOException {
        for (long[] s : sections) {
            long delta = rva - s[0];
            if (delta >= 0 && delta + bytes <= s[1]) return s[2] + delta;
        }
        throw new IOException("Unmapped RVA");
    }

    public static GameMode detect(File exe) {
        if (!exe.getName().toLowerCase(Locale.ROOT).endsWith(".exe")) return CONTAINER;
        try (RandomAccessFile f = new RandomAccessFile(exe, "r")) {
            if (word(f, 0) != 0x5a4d) return CONTAINER;
            long pe = dword(f, 60);
            if (dword(f, pe) != 0x4550) return CONTAINER;
            int count = word(f, pe + 6), header = word(f, pe + 20);
            if (count == 0 || count > 96) return CONTAINER;
            long opt = pe + 24;
            int magic = word(f, opt);
            if (magic != 0x10b && magic != 0x20b) return CONTAINER;
            int directory = magic == 0x10b ? 96 : 112;
            if (header < directory + 16 || dword(f, opt + directory - 4) < 2) return CONTAINER;
            long imports = dword(f, opt + directory + 8);
            int limit = (int)Math.min(256, dword(f, opt + directory + 12) / 20);
            if (imports == 0 || limit == 0) return CONTAINER;
            long[][] sections = new long[count][3];
            for (int i = 0; i < count; i++) {
                long pos = opt + header + 40L * i;
                sections[i][0] = dword(f, pos + 12);
                sections[i][1] = dword(f, pos + 16);
                sections[i][2] = dword(f, pos + 20);
            }
            boolean classic = false, modern = false, dx12 = false;
            byte[] name = new byte[16];
            for (int i = 0; i < limit; i++) {
                long rva = dword(f, offset(sections, imports + i * 20L, 20) + 12);
                if (rva == 0) {
                    if (dx12) return DX12;
                    return classic && !modern && magic == 0x10b ? CLASSIC : CONTAINER;
                }
                f.seek(offset(sections, rva, 1));
                f.readFully(name);
                int n = 0;
                while (n < name.length && name[n] != 0) n++;
                String dll = new String(name, 0, n, StandardCharsets.US_ASCII).toLowerCase(Locale.ROOT);
                if (dll.equals("d3d12.dll")) dx12 = true;
                if (dll.equals("ddraw.dll")) classic = true;
                if (dll.matches("d3d(8|9|10|11)\\.dll|opengl32\\.dll|vulkan-1\\.dll")) modern = true;
            }
        } catch (IOException | SecurityException ignored) { }
        return CONTAINER;
    }
}
