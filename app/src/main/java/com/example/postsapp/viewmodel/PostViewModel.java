package com.example.postsapp.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.postsapp.domain.GetPostsUseCase;
import com.example.postsapp.domain.Result;
import com.example.postsapp.model.Post;

import java.util.ArrayList;
import java.util.List;

/**
 * Exposes post list state (loading/success/error) and pagination to
 * {@link com.example.postsapp.ui.PostsListFragment}, surviving configuration
 * changes (e.g. rotation) as any ViewModel does.
 * <p>
 * Built with a plain public constructor (not {@code @Inject}) and instantiated
 * through {@link com.example.postsapp.di.PostViewModelFactory} — this project
 * has no DI framework, so the Fragment supplies the factory itself instead of
 * relying on {@code @HiltViewModel} to generate one.
 */
public class PostViewModel extends ViewModel {

    private final GetPostsUseCase getPostsUseCase;

    private final MutableLiveData<Result<List<Post>>> state = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingMore = new MutableLiveData<>(false);
    private final List<Post> accumulatedPosts = new ArrayList<>();

    private int currentPage = 1;
    private boolean isLastPage = false;
    private boolean isLoadingPage = false;
    private boolean hasLoadedOnce = false;

    /** @param getPostsUseCase the use case this ViewModel delegates all data fetching to */
    public PostViewModel(GetPostsUseCase getPostsUseCase) {
        this.getPostsUseCase = getPostsUseCase;
    }

    /** Observable UI state: {@link Result.Loading}, {@link Result.Success}, or {@link Result.Error}. */
    public LiveData<Result<List<Post>>> getState() {
        return state;
    }

    /** True while a pagination page (page &gt; 1) is being fetched — drives the list footer. */
    public LiveData<Boolean> isLoadingMore() {
        return loadingMore;
    }

    /**
     * Loads the first page of posts.
     *
     * @param forceRefresh if false and the first page was already loaded once
     *                      this call, this is a no-op (prevents re-fetching on
     *                      e.g. fragment recreation); if true (pull-to-refresh),
     *                      always re-fetches from page 1.
     */
    public void loadFirstPage(boolean forceRefresh) {
        if (hasLoadedOnce && !forceRefresh) {
            return;
        }
        hasLoadedOnce = true;
        currentPage = 1;
        isLastPage = false;
        accumulatedPosts.clear();
        fetchPage(currentPage);
    }

    /**
     * Loads the next page for infinite scroll. Ignored while a page is
     * already loading, or once the last page has been reached.
     */
    public void loadNextPage() {
        if (isLoadingPage || isLastPage) {
            return;
        }
        currentPage++;
        fetchPage(currentPage);
    }

    /** Fetches {@code page} through the use case and updates {@link #state} accordingly. */
    private void fetchPage(int page) {
        isLoadingPage = true;
        if (page == 1) {
            loadingMore.postValue(false);
            state.postValue(Result.loading());
        } else {
            loadingMore.postValue(true);
        }

        getPostsUseCase.execute(page, new GetPostsUseCase.Callback() {
            @Override
            public void onCache(List<Post> cachedPosts) {
                // Show cached data immediately while the network call is in flight.
                if (accumulatedPosts.isEmpty()) {
                    state.postValue(Result.success(new ArrayList<>(cachedPosts)));
                }
            }

            @Override
            public void onSuccess(List<Post> posts, boolean lastPage) {
                isLoadingPage = false;
                loadingMore.postValue(false);
                isLastPage = lastPage;
                accumulatedPosts.addAll(posts);
                state.postValue(Result.success(new ArrayList<>(accumulatedPosts)));
            }

            @Override
            public void onError(String message) {
                isLoadingPage = false;
                loadingMore.postValue(false);
                // Keep whatever was already accumulated (cache/previous pages);
                // only surface a hard error if we have nothing to show at all.
                if (accumulatedPosts.isEmpty()) {
                    state.postValue(Result.error(message));
                } else {
                    state.postValue(Result.success(new ArrayList<>(accumulatedPosts)));
                }
            }
        });
    }
}
