package com.example.postsapp.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * Room data-access object for the local posts cache.
 * Room generates the implementation of this interface at compile time.
 */
@Dao
public interface PostDao {

    /** Returns every cached post, ordered by id ascending. */
    @Query("SELECT * FROM cached_posts ORDER BY id ASC")
    List<PostEntity> getAll();

    /** Inserts (or replaces, on id conflict) the given posts. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<PostEntity> posts);

    /** Wipes the entire cache; called before writing a fresh page 1 from the network. */
    @Query("DELETE FROM cached_posts")
    void clearAll();

    /** Number of posts currently cached (handy for debugging/diagnostics). */
    @Query("SELECT COUNT(*) FROM cached_posts")
    int count();
}
