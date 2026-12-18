package com.winlator.cmod.core;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import static org.junit.Assert.*;

public class GameModeTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    private File exe(boolean x64, String... imports) throws Exception {
        ByteBuffer b = ByteBuffer.allocate(2048).order(ByteOrder.LITTLE_ENDIAN);
        b.putShort(0, (short)0x5a4d).putInt(60,128).putInt(128,0x4550);
        int opt=152, size=x64?240:224, directory=opt+(x64?112:96);
        b.putShort(134,(short)1).putShort(148,(short)size).putShort(opt,(short)(x64?0x20b:0x10b));
        b.putInt(directory-4,16).putInt(directory+8,4096).putInt(directory+12,(imports.length+1)*20);
        b.putInt(opt+size+12,4096).putInt(opt+size+16,1536).putInt(opt+size+20,512);
        for(int i=0;i<imports.length;i++) {
            b.putInt(512+i*20+12,4608+i*64);
            b.position(1024+i*64);
            b.put(imports[i].getBytes(StandardCharsets.US_ASCII));
        }
        File f=File.createTempFile("game title ", ".EXE",folder.getRoot());
        Files.write(f.toPath(), b.array());
        return f;
    }

    @Test public void modern() throws Exception {
        assertEquals(GameMode.DX12,GameMode.detect(exe(true,"kernel32.dll","D3D12.DLL")));
        assertEquals(GameMode.DX12,GameMode.detect(exe(false,"d3d12.dll")));
        assertEquals(GameMode.CONTAINER,GameMode.detect(exe(true,"d3d11.dll")));
    }
    @Test public void old2d() throws Exception {
        assertEquals(GameMode.CLASSIC,GameMode.detect(exe(false,"ddraw.dll","user32.dll")));
        assertEquals(GameMode.CONTAINER,GameMode.detect(exe(true,"ddraw.dll")));
        assertEquals(GameMode.CONTAINER,GameMode.detect(exe(false,"ddraw.dll","d3d9.dll")));
    }
    @Test public void unknown() throws Exception {
        File f=exe(false,"ddraw.dll");
        Files.write(f.toPath(),new byte[]{77,90});
        assertEquals(GameMode.CONTAINER,GameMode.detect(f));
        assertEquals(GameMode.CONTAINER,GameMode.detect(new File("missing.exe")));
        assertEquals(GameMode.AUTO,GameMode.from("obsolete"));
    }
    @Test public void settings() {
        KeyValueSet c=new KeyValueSet("framerate=60,vkd3dVersion=None,renderer=vulkan");
        assertEquals("dxvk+vkd3d",GameMode.DX12.apply("wined3d",c));
        assertEquals("2.14.1",c.get("vkd3dVersion"));
        GameMode.CLASSIC.apply("",c);
        assertEquals("cnc-ddraw",c.get("ddrawrapper"));
        assertEquals("None",c.get("vkd3dVersion"));
        GameMode.DX11.apply("",c);
        assertEquals("none",c.get("ddrawrapper"));
        assertEquals("wined3d",GameMode.OPENGL.apply("",c));
        assertEquals("gl",c.get("renderer"));
        assertEquals("60",c.get("framerate"));
        assertEquals("original",GameMode.CONTAINER.apply("original",c));
    }
    @Test public void paths() {
        Iterable<String[]> drives=Arrays.asList(new String[]{"F","/sdcard"},new String[]{"D","/sdcard/Download/"});
        assertEquals("D:\\เกม 2D\\Play Now.exe", GameMode.windowsPath("/sdcard/Download/เกม 2D/Play Now.exe","/home",drives));
        assertEquals("F:\\Download2\\a.exe", GameMode.windowsPath("/sdcard/Download2/a.exe","/home",drives));
        assertEquals("C:\\Game.exe",GameMode.windowsPath("/home/.wine/drive_c/Game.exe","/home",drives));
        assertEquals("/other/a.exe", GameMode.windowsPath("/other/a.exe","/home",Collections.emptyList()));
        assertNotEquals(GameMode.key(1,new File("game.exe")),GameMode.key(2,new File("game.exe")));
    }
}
