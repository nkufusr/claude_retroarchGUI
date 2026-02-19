package com.retroarch.gui.data.db;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Platform/system entity representing a game console (NES, SNES, etc.).
 */
@Entity(tableName = "platforms",
        indices = {@Index(value = "platform_id", unique = true)})
public class PlatformEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "platform_id")
    public String platformId = "";

    @NonNull
    @ColumnInfo(name = "display_name")
    public String displayName = "";

    @ColumnInfo(name = "roms_path")
    public String romsPath;

    @ColumnInfo(name = "core_key")
    public String coreKey;

    @ColumnInfo(name = "emulator_package")
    public String emulatorPackage;

    @ColumnInfo(name = "game_count")
    public int gameCount;

    @ColumnInfo(name = "last_imported")
    public long lastImported;
}
