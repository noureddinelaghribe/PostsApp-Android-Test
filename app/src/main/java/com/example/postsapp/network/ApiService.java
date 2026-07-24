package com.example.postsapp.network;

import com.example.postsapp.model.Post;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Retrofit API contract for the JSONPlaceholder posts endpoint
 * ({@code https://jsonplaceholder.typicode.com/}).
 */
public interface ApiService {

    /**
     * Fetches one page of posts. JSONPlaceholder supports real server-side
     * pagination via the {@code _page}/{@code _limit} query parameters, so
     * this is genuine pagination, not a client-side illusion over one big list.
     *
     * @param page  1-based page number
     * @param limit number of posts per page
     */
    @GET("posts")
    Call<List<Post>> getPostsPage(@Query("_page") int page, @Query("_limit") int limit);
}
