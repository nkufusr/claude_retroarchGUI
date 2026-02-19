package com.retroarch.gui.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * Data access object for game records.
 */
@Dao
public interface GameDao {

    @Query("SELECT * FROM games WHERE platform_id = :platformId AND hidden = 0 ORDER BY name COLLATE NOCASE")
    List<GameEntity> getByPlatform(long platformId);

    @Query("SELECT * FROM games WHERE favorite = 1 AND hidden = 0 ORDER BY name COLLATE NOCASE")
    List<GameEntity> getFavorites();

    @Query("SELECT * FROM games WHERE last_played IS NOT NULL AND hidden = 0 ORDER BY last_played DESC LIMIT :limit")
    List<GameEntity> getRecentlyPlayed(int limit);

    @Query("SELECT * FROM games WHERE name LIKE '%' || :query || '%' AND hidden = 0 ORDER BY name COLLATE NOCASE")
    List<GameEntity> searchByName(String query);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<GameEntity> games);

    @Update
    void update(GameEntity game);

    @Query("UPDATE games SET favorite = NOT favorite WHERE id = :gameId")
    void toggleFavorite(long gameId);

    @Query("UPDATE games SET play_count = play_count + 1, last_played = :timestamp WHERE id = :gameId")
    void recordPlay(long gameId, long timestamp);
}
