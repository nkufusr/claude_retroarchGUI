package com.retroarch.gui.data.db;

import org.junit.Test;

import static org.junit.Assert.*;

public class PlatformEntityTest {

    @Test
    public void defaultFieldValues() {
        PlatformEntity entity = new PlatformEntity();
        assertEquals("", entity.platformId);
        assertEquals("", entity.displayName);
        assertNull(entity.romsPath);
        assertNull(entity.coreKey);
        assertNull(entity.emulatorPackage);
        assertEquals(0, entity.gameCount);
        assertEquals(0, entity.lastImported);
    }

    @Test
    public void fieldAssignment() {
        PlatformEntity entity = new PlatformEntity();
        entity.platformId = "nes";
        entity.displayName = "Nintendo Entertainment System";
        entity.romsPath = "/sdcard/roms/nes";
        entity.coreKey = "fceumm";
        entity.emulatorPackage = "com.retroarch";
        entity.gameCount = 42;
        entity.lastImported = 1700000000L;

        assertEquals("nes", entity.platformId);
        assertEquals("Nintendo Entertainment System", entity.displayName);
        assertEquals("/sdcard/roms/nes", entity.romsPath);
        assertEquals("fceumm", entity.coreKey);
        assertEquals("com.retroarch", entity.emulatorPackage);
        assertEquals(42, entity.gameCount);
        assertEquals(1700000000L, entity.lastImported);
    }
}
