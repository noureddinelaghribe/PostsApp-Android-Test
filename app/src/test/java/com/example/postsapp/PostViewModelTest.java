package com.example.postsapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.postsapp.domain.GetPostsUseCase;
import com.example.postsapp.domain.Result;
import com.example.postsapp.model.Post;
import com.example.postsapp.viewmodel.PostViewModel;

import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Covers {@link PostViewModel}'s state machine — the most business-critical,
 * easy-to-regress logic in the app: pagination bookkeeping (page numbers,
 * "last page" detection) and the "keep showing old data on a later error"
 * behaviour. A hand-written {@link FakeGetPostsUseCase} stands in for the
 * real network/cache use case so these tests run instantly on the JVM,
 * with no Android framework, network, or database involved.
 */
public class PostViewModelTest {

    /**
     * Runs LiveData's postValue()/setValue() synchronously on the calling
     * thread instead of posting to the (non-existent, in a JVM unit test)
     * main-thread Looper.
     */
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Test
    public void loadFirstPage_onSuccess_publishesSuccessWithReturnedPosts() {
        FakeGetPostsUseCase fake = new FakeGetPostsUseCase();
        fake.nextPosts = Arrays.asList(post(1), post(2));
        fake.nextIsLastPage = false;

        PostViewModel viewModel = new PostViewModel(fake);
        viewModel.loadFirstPage(false);

        Result<List<Post>> result = viewModel.getState().getValue();
        assertTrue(result instanceof Result.Success);
        assertEquals(2, ((Result.Success<List<Post>>) result).getData().size());
    }

    @Test
    public void loadNextPage_appendsToPreviousResults() {
        FakeGetPostsUseCase fake = new FakeGetPostsUseCase();
        fake.nextPosts = Arrays.asList(post(1), post(2));
        fake.nextIsLastPage = false;

        PostViewModel viewModel = new PostViewModel(fake);
        viewModel.loadFirstPage(false);

        fake.nextPosts = Arrays.asList(post(3), post(4));
        viewModel.loadNextPage();

        Result<List<Post>> result = viewModel.getState().getValue();
        List<Post> data = ((Result.Success<List<Post>>) result).getData();
        assertEquals(4, data.size()); // accumulated, not replaced
    }

    @Test
    public void loadNextPage_isIgnoredOnceLastPageReached() {
        FakeGetPostsUseCase fake = new FakeGetPostsUseCase();
        fake.nextPosts = Arrays.asList(post(1));
        fake.nextIsLastPage = true; // page 1 is already the last page

        PostViewModel viewModel = new PostViewModel(fake);
        viewModel.loadFirstPage(false);

        int callsBefore = fake.executeCallCount;
        viewModel.loadNextPage();

        assertEquals("loadNextPage should be a no-op past the last page",
                callsBefore, fake.executeCallCount);
    }

    @Test
    public void onError_withNoDataYet_publishesError() {
        FakeGetPostsUseCase fake = new FakeGetPostsUseCase();
        fake.shouldFail = true;
        fake.errorMessage = "Erreur réseau";

        PostViewModel viewModel = new PostViewModel(fake);
        viewModel.loadFirstPage(false);

        Result<List<Post>> result = viewModel.getState().getValue();
        assertTrue(result instanceof Result.Error);
        assertEquals("Erreur réseau", ((Result.Error<List<Post>>) result).getMessage());
    }

    @Test
    public void onError_afterPreviousSuccess_keepsShowingPreviousData() {
        FakeGetPostsUseCase fake = new FakeGetPostsUseCase();
        fake.nextPosts = Arrays.asList(post(1), post(2));
        fake.nextIsLastPage = false;

        PostViewModel viewModel = new PostViewModel(fake);
        viewModel.loadFirstPage(false); // page 1 succeeds

        fake.shouldFail = true;
        fake.errorMessage = "Erreur réseau";
        viewModel.loadNextPage(); // page 2 fails

        Result<List<Post>> result = viewModel.getState().getValue();
        assertTrue("should still show the previously accumulated posts, not an error screen",
                result instanceof Result.Success);
        assertEquals(2, ((Result.Success<List<Post>>) result).getData().size());
    }

    private Post post(int id) {
        return Post.fromCache(id, 1, "title " + id, "body " + id);
    }

    /**
     * Hand-written test double for {@link GetPostsUseCase}. Extends the real
     * class (passing {@code null} for the repository it never touches) and
     * overrides {@link #execute} to synchronously report whatever this test
     * configured, instead of hitting the network/cache.
     */
    private static class FakeGetPostsUseCase extends GetPostsUseCase {
        List<Post> nextPosts = new ArrayList<>();
        boolean nextIsLastPage = true;
        boolean shouldFail = false;
        String errorMessage = "error";
        int executeCallCount = 0;

        FakeGetPostsUseCase() {
            super(null);
        }

        @Override
        public void execute(int page, Callback callback) {
            executeCallCount++;
            if (shouldFail) {
                callback.onError(errorMessage);
            } else {
                callback.onSuccess(nextPosts, nextIsLastPage);
            }
        }
    }
}
