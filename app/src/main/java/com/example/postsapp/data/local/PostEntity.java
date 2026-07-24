package com.example.postsapp.data.local;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room entity used to cache posts locally, enabling an offline-first
 * experience: the list is shown instantly from cache, then refreshed
 * from the network when available.
 * <p>
 * Deliberately kept as a separate type from {@link com.example.postsapp.model.Post}
 * (rather than annotating Post itself with Room annotations): it decouples
 * the persistence schema from the network/Gson model, so either can change
 * independently.
 */
@Entity(tableName = "cached_posts")
public class PostEntity {

    @PrimaryKey
    private int id;

    @ColumnInfo(name = "user_id")
    private int userId;

    private String title;

    private String body;

    /**
     * @param id     the post's unique id (primary key)
     * @param userId the id of the post's (fake) author
     * @param title  the post's title
     * @param body   the post's full text content
     */
    public PostEntity(int id, int userId, String title, String body) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.body = body;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }
}
