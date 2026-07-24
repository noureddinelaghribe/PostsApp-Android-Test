package com.example.postsapp.model;

import com.google.gson.annotations.SerializedName;

/**
 * Data model representing a post returned by the JSONPlaceholder API
 * (endpoint: {@code https://jsonplaceholder.typicode.com/posts}).
 * <p>
 * Deserialized by Gson via reflection, hence the no-args constructor and
 * the {@link SerializedName} annotations mapping each JSON field.
 */
public class Post {

    @SerializedName("id")
    private int id;

    @SerializedName("userId")
    private int userId;

    @SerializedName("title")
    private String title;

    @SerializedName("body")
    private String body;

    /** Required by Gson for reflective deserialization. */
    public Post() {
    }

    /**
     * Builds a Post instance from locally cached (Room) data, so the UI
     * layer only ever deals with one model type regardless of whether the
     * data came from the network or the cache.
     */
    public static Post fromCache(int id, int userId, String title, String body) {
        Post post = new Post();
        post.id = id;
        post.userId = userId;
        post.title = title;
        post.body = body;
        return post;
    }

    /** The post's unique id, as assigned by the API. */
    public int getId() {
        return id;
    }

    /** The id of the (fake) author who wrote this post. */
    public int getUserId() {
        return userId;
    }

    /** The post's title, shown in the list and at the top of the detail screen. */
    public String getTitle() {
        return title;
    }

    /** The post's full text content, shown on the detail screen only. */
    public String getBody() {
        return body;
    }
}
