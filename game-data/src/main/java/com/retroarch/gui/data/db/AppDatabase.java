package com.retroarch.gui.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * Room database singleton for the application.
 * Version 1 with destructive migration (acceptable for v1.0).
 */
@Database(entities = {PlatformEntity.class, GameEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DB_NAME = "retroarch_gui.db";

    private static volatile AppDatabase instance;

    public abstract PlatformDao platformDao();
    public abstract GameDao gameDao();

    /**
     * Thread-safe singleton accessor.
     * Uses fallbackToDestructiveMigration since we are at version 1
     * and prefer a clean slate over complex migrations during early development.
     */
    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DB_NAME)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
