package com.winlator.cmod.xenvironment;

import java.io.*;
import java.net.*;
import java.security.*;
import java.util.function.LongConsumer;

/** Private staging only. Never extract network data until both size and digest match. */
enum LitePack {
    IMAGE("imagefs.tar.zst", 150291380L, "98b032b37aa66a82916ab09cfc01e38f1af9737e9fa6202ab94054577218e9c0"),
    PROTON("proton-11.0-7-arm64ec.tar.zst", 112607135L, "1ef0bb9efceb2278933b3fa2bfd374999b0d9a7c74045b67b9af8a9b5260f734");

    private static final String BASE = "https://media.githubusercontent.com/media/shio-end/WinX/8b91452ecf26ca5b8743bdad4d3468e43d4bfa3f/runtime/";
    final long size;
    final String name, hash;

    LitePack(String name, long size, String hash) {
        this.name = name;
        this.size = size;
        this.hash = hash;
    }

    File fetch(File dir, LongConsumer progress) throws Exception {
        File file = new File(dir, name);
        if (file.length() == size) {
            try (InputStream in = new FileInputStream(file)) {
                if (verify(in, null, progress)) return file;
            }
        }
        HttpURLConnection c = (HttpURLConnection)new URL(BASE + name).openConnection();
        c.setConnectTimeout(20000);
        c.setReadTimeout(45000);
        c.setUseCaches(false);
        c.setRequestProperty("Accept-Encoding", "identity");
        boolean valid = false;
        try {
            if (c.getResponseCode() != 200 || !"https".equals(c.getURL().getProtocol()))
                throw new IOException("Runtime download failed");
            try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(file)) {
                if (!verify(in, out, progress)) throw new IOException("Invalid runtime digest");
            }
            valid = true;
            return file;
        } finally {
            c.disconnect();
            if (!valid) file.delete();
        }
    }

    boolean verify(InputStream in, OutputStream out, LongConsumer progress) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[131072];
        long total = 0, last = 0;
        for (int n; (n = in.read(buffer)) != -1;) {
            total += n;
            if (total > size) return false;
            digest.update(buffer, 0, n);
            if (out != null) out.write(buffer, 0, n);
            if (total - last >= 2000000L || total == size) {
                progress.accept(total);
                last = total;
            }
        }
        return total == size && hash.equals(String.format(java.util.Locale.ROOT, "%064x",
                new java.math.BigInteger(1, digest.digest())));
    }
}
