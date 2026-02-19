package com.retroarch.gui.data;

import android.content.Context;

import com.retroarch.gui.data.db.AppDatabase;
import com.retroarch.gui.data.db.GameDao;
import com.retroarch.gui.data.db.GameEntity;
import com.retroarch.gui.data.db.PlatformDao;
import com.retroarch.gui.data.db.PlatformEntity;

import java.util.List;

/**
 * Facade over Room DAOs providing a simplified data access API.
 * All methods are synchronous -- callers must invoke from background threads.
 */
public class GameRepository {

    private final PlatformDao platformDao;
    private final GameDao gameDao;

    public GameRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.platformDao = db.platformDao();
        this.gameDao = db.gameDao();
    }

    /** For testing: inject DAOs directly. */
    public GameRepository(PlatformDao platformDao, GameDao gameDao) {
        this.platformDao = platformDao;
        this.gameDao = gameDao;
    }

    public List<PlatformEntity> getPlatforms() {
        return platformDao.getAll();
    }

    public PlatformEntity getPlatformById(String platformId) {
        return platformDao.getById(platformId);
    }

    public long insertPlatform(PlatformEntity platform) {
        return platformDao.insert(platform);
    }

    public List<GameEntity> getGamesByPlatform(long platformId) {
        return gameDao.getByPlatform(platformId);
    }

    public List<GameEntity> getFavorites() {
        return gameDao.getFavorites();
    }

    public List<GameEntity> getRecentlyPlayed() {
        return gameDao.getRecentlyPlayed(50);
    }

    public List<GameEntity> searchGames(String query) {
        return gameDao.searchByName(query);
    }

    public void insertGames(List<GameEntity> games) {
        gameDao.insertAll(games);
    }

    public void toggleFavorite(long gameId) {
        gameDao.toggleFavorite(gameId);
    }

    public void recordPlay(long gameId) {
        gameDao.recordPlay(gameId, System.currentTimeMillis() / 1000);
    }
}
