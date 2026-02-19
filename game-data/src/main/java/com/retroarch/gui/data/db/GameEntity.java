package com.retroarch.gui.data.db;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Game entity representing a single ROM with its metadata.
 */
@Entity(tableName = "games",
        indices = {
            @Index("platform_id"),
            @Index(value = {"platform_id", "key_id"}, unique = true),
            @Index(value = "favorite"),
            @Index(value = "last_played"),
            @Index(value = "name")
        },
        foreignKeys = @ForeignKey(
            entity = PlatformEntity.class,
            parentColumns = "id",
            childColumns = "platform_id",
            onDelete = ForeignKey.CASCADE
        ))
public class GameEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "key_id")
    public String keyId = "";

    @ColumnInfo(name = "platform_id")
    public long platformId;

    @NonNull
    public String name = "";

    @NonNull
    @ColumnInfo(name = "rom_path")
    public String romPath = "";

    @ColumnInfo(name = "image_path")
    public String imagePath;

    public String description;

    public String developer;

    public String publisher;

    public String genre;

    public String players;

    @ColumnInfo(name = "release_date")
    public String releaseDate;

    public Float rating;

    public boolean favorite;

    @ColumnInfo(name = "play_count")
    public int playCount;

    @ColumnInfo(name = "last_played")
    public Long lastPlayed;

    public boolean hidden;
}
