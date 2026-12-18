package com.winlator.cmod.xenvironment;

import java.io.*;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicLong;

/** Run in an empty staging directory with a JDK and HTTPS access. */
public class LitePackCheck {
    public static void main(String[] args) throws Exception {
        File staging = Files.createTempDirectory(new File(args[0]).toPath(), "lite-").toFile();
        for (LitePack pack : LitePack.values()) {
            AtomicLong received = new AtomicLong();
            File file = pack.fetch(staging, received::set);
            if (file.length() != pack.size || received.get() != pack.size) throw new IOException(pack.name);
            try (FileInputStream in = new FileInputStream(file)) {
                if (!pack.verify(in, null, received::set)) throw new IOException("Invalid file");
            }
            try (RandomAccessFile f = new RandomAccessFile(file, "rw")) {
                int first = f.read();
                f.seek(0);
                f.write(first ^ 1);
            }
            try (FileInputStream in = new FileInputStream(file)) {
                if (pack.verify(in, null, received::set)) throw new IOException("Accepted corruption");
            }
            if (pack.verify(new ByteArrayInputStream(new byte[8]), null, received::set))
                throw new IOException("Accepted truncation");
            Files.delete(file.toPath());
            System.out.println(pack.name + " HTTPS, hash, corruption and truncation checks passed");
        }
        Files.delete(staging.toPath());
    }
}
