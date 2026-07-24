package com.example.postsapp.repository;

import androidx.annotation.NonNull;

import com.example.postsapp.data.local.PostDao;
import com.example.postsapp.data.local.PostEntity;
import com.example.postsapp.model.Post;
import com.example.postsapp.network.ApiService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Single source of truth for {@link Post} data, offline-first.
 * <p>
 * Sequence for every {@link #loadPage(int, PageCallback)} call on page 1:
 * <ol>
 *   <li>Immediately returns whatever is cached locally in Room, if any
 *       ({@link PageCallback#onCacheLoaded(List)}), so the UI has something
 *       to show instantly, even offline.</li>
 *   <li>Fetches the same page from the network in the background.</li>
 *   <li>On success, replaces the cache with the fresh data and calls
 *       {@link PageCallback#onNetworkSuccess(List, boolean)}.</li>
 *   <li>On failure, calls {@link PageCallback#onNetworkError(String)} —
 *       the caller decides whether to keep showing the cached/previous data
 *       or surface a full error state.</li>
 * </ol>
 * Pages after the first are network-only (no cache write), since only the
 * first page is meant to be available offline.
 * <p>
 * Constructed manually via {@link com.example.postsapp.di.ServiceLocator}
 * rather than through a DI framework; both dependencies are interfaces
 * ({@link ApiService}, {@link PostDao}) so tests can pass hand-written fakes.
 */
public class PostRepository {

    /** Callback describing the three possible outcomes of {@link #loadPage}. */
    public interface PageCallback {

        /** Called at most once per {@code loadPage(1, ...)} call, if a cache exists. */
        void onCacheLoaded(List<Post> cachedPosts);

        /**
         * Called when the network request for the requested page succeeds.
         *
         * @param freshPosts the posts returned for that page
         * @param isLastPage true if this page had fewer than {@link #PAGE_SIZE} items,
         *                    meaning there is nothing more to paginate
         */
        void onNetworkSuccess(List<Post> freshPosts, boolean isLastPage);

        /** Called when the network request fails (no connectivity, timeout, HTTP error, ...). */
        void onNetworkError(String message);
    }

    private static final int PAGE_SIZE = 20;

    private final ApiService apiService;
    private final PostDao postDao;
    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();

    /**
     * @param apiService Retrofit client used to fetch posts from the network
     * @param postDao    Room DAO used to read/write the local cache
     */
    public PostRepository(ApiService apiService, PostDao postDao) {
        this.apiService = apiService;
        this.postDao = postDao;
    }

    /**
     * Loads one page of posts, offline-first.
     *
     * @param page     1-based page number
     * @param callback receives the cache hit (page 1 only), then the network result
     */
    public void loadPage(int page, @NonNull PageCallback callback) {
        // 1) Serve cache instantly for page 1 (first paint, offline-friendly).
        if (page == 1) {
            dbExecutor.execute(() -> {
                List<PostEntity> cached = postDao.getAll();
                if (!cached.isEmpty()) {
                    callback.onCacheLoaded(mapEntitiesToPosts(cached));
                }
            });
        }

        // 2) Always try the network for the freshest data / next pages.
        apiService.getPostsPage(page, PAGE_SIZE).enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(@NonNull Call<List<Post>> call, @NonNull Response<List<Post>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Post> posts = response.body();
                    boolean isLastPage = posts.size() < PAGE_SIZE;
                    callback.onNetworkSuccess(posts, isLastPage);

                    if (page == 1) {
                        dbExecutor.execute(() -> {
                            postDao.clearAll();
                            postDao.insertAll(mapPostsToEntities(posts));
                        });
                    }
                } else {
                    callback.onNetworkError("Erreur serveur (code " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Post>> call, @NonNull Throwable t) {
                callback.onNetworkError(t.getMessage() != null ? t.getMessage() : "Erreur réseau");
            }
        });
    }

    /** Maps Room entities back to the Gson-facing {@link Post} model used by the UI layer. */
    private List<Post> mapEntitiesToPosts(List<PostEntity> entities) {
        List<Post> posts = new ArrayList<>();
        for (PostEntity e : entities) {
            posts.add(Post.fromCache(e.getId(), e.getUserId(), e.getTitle(), e.getBody()));
        }
        return posts;
    }

    /** Maps network {@link Post} results to Room entities for caching. */
    private List<PostEntity> mapPostsToEntities(List<Post> posts) {
        List<PostEntity> entities = new ArrayList<>();
        for (Post p : posts) {
            entities.add(new PostEntity(p.getId(), p.getUserId(), p.getTitle(), p.getBody()));
        }
        return entities;
    }
}
