package com.retroarch.gui.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * Data access object for platform/system records.
 */
@Dao
public interface PlatformDao {

    @Query("SELECT * FROM platforms ORDER BY display_name COLLATE NOCASE")
    List<PlatformEntity> getAll();

    @Query("SELECT * FROM platforms WHERE platform_id = :platformId LIMIT 1")
    PlatformEntity getById(String platformId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(PlatformEntity platform);

    @Update
    void update(PlatformEntity platform);

    @Query("UPDATE platforms SET game_count = :count WHERE id = :id")
    void updateGameCount(long id, int count);
}
