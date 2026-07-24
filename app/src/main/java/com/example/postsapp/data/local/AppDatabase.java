package com.example.postsapp.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;

/**
 * The app's single Room database, holding just the {@link PostEntity} cache
 * table for now. {@code exportSchema} is disabled since this is a small,
 * single-table cache with no migration history to track.
 */
@Database(entities = {PostEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    /** Room generates the implementation of this accessor. */
    public abstract PostDao postDao();
}
