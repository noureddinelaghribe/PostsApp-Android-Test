package com.example.postsapp.domain;

import com.example.postsapp.model.Post;
import com.example.postsapp.repository.PostRepository;

import java.util.List;

/**
 * Encapsulates the single business rule "fetch a page of posts, offline
 * -first" so the ViewModel doesn't talk to the {@link PostRepository}
 * directly. Thin today (it just forwards to the repository), but gives us
 * one seam to add business logic later (filtering, sorting, combining
 * multiple sources) without touching the ViewModel or the Repository.
 */
public class GetPostsUseCase {

    /** Mirrors {@link PostRepository.PageCallback} with UseCase-facing naming. */
    public interface Callback {

        /** A cached page was found locally and is shown immediately. */
        void onCache(List<Post> cachedPosts);

        /** The network call for this page succeeded. */
        void onSuccess(List<Post> posts, boolean isLastPage);

        /** The network call for this page failed. */
        void onError(String message);
    }

    private final PostRepository repository;

    /** @param repository the repository this use case delegates to */
    public GetPostsUseCase(PostRepository repository) {
        this.repository = repository;
    }

    /**
     * Fetches the given page and reports cache/success/error back through
     * {@code callback}, in that order (cache is optional and only possible
     * on page 1).
     */
    public void execute(int page, Callback callback) {
        repository.loadPage(page, new PostRepository.PageCallback() {
            @Override
            public void onCacheLoaded(List<Post> cachedPosts) {
                callback.onCache(cachedPosts);
            }

            @Override
            public void onNetworkSuccess(List<Post> freshPosts, boolean isLastPage) {
                callback.onSuccess(freshPosts, isLastPage);
            }

            @Override
            public void onNetworkError(String message) {
                callback.onError(message);
            }
        });
    }
}
