package com.retroarch.gui.data.db;

import org.junit.Test;

import static org.junit.Assert.*;

public class GameEntityTest {

    @Test
    public void defaultFieldValues() {
        GameEntity entity = new GameEntity();
        assertEquals("", entity.keyId);
        assertEquals(0, entity.platformId);
        assertEquals("", entity.name);
        assertEquals("", entity.romPath);
        assertNull(entity.imagePath);
        assertNull(entity.description);
        assertNull(entity.developer);
        assertNull(entity.publisher);
        assertNull(entity.genre);
        assertNull(entity.players);
        assertNull(entity.releaseDate);
        assertNull(entity.rating);
        assertFalse(entity.favorite);
        assertEquals(0, entity.playCount);
        assertNull(entity.lastPlayed);
        assertFalse(entity.hidden);
    }

    @Test
    public void fieldAssignment() {
        GameEntity entity = new GameEntity();
        entity.keyId = "super-mario-bros";
        entity.platformId = 1;
        entity.name = "Super Mario Bros.";
        entity.romPath = "/sdcard/roms/nes/smb.nes";
        entity.imagePath = "/sdcard/roms/nes/images/smb.png";
        entity.description = "Classic platformer";
        entity.developer = "Nintendo";
        entity.publisher = "Nintendo";
        entity.genre = "Platform";
        entity.players = "1-2";
        entity.releaseDate = "19850913";
        entity.rating = 0.95f;
        entity.favorite = true;
        entity.playCount = 10;
        entity.lastPlayed = 1700000000L;
        entity.hidden = false;

        assertEquals("super-mario-bros", entity.keyId);
        assertEquals(1, entity.platformId);
        assertEquals("Super Mario Bros.", entity.name);
        assertEquals("/sdcard/roms/nes/smb.nes", entity.romPath);
        assertEquals("Classic platformer", entity.description);
        assertTrue(entity.favorite);
        assertEquals(10, entity.playCount);
        assertEquals(Long.valueOf(1700000000L), entity.lastPlayed);
        assertEquals(Float.valueOf(0.95f), entity.rating);
    }

    @Test
    public void hiddenDefaultIsFalse() {
        GameEntity entity = new GameEntity();
        assertFalse(entity.hidden);
        entity.hidden = true;
        assertTrue(entity.hidden);
    }
}
