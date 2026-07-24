package com.example.postsapp.ui;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.postsapp.R;
import com.example.postsapp.adapter.LoadingFooterAdapter;
import com.example.postsapp.adapter.PostAdapter;
import com.example.postsapp.databinding.FragmentPostsListBinding;
import com.example.postsapp.di.PostViewModelFactory;
import com.example.postsapp.di.ServiceLocator;
import com.example.postsapp.domain.Result;
import com.example.postsapp.model.Post;
import com.example.postsapp.utils.SessionManager;
import com.example.postsapp.utils.ShimmerHelper;
import com.example.postsapp.viewmodel.PostViewModel;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Displays the (paginated, offline-cached) list of posts, with search,
 * pull-to-refresh, infinite scroll, a custom loading placeholder for the
 * very first API load, an empty-state view, and a visible logout button.
 */
public class PostsListFragment extends Fragment {

    private FragmentPostsListBinding binding;
    private PostViewModel viewModel;
    private PostAdapter adapter;
    private LoadingFooterAdapter footerAdapter;
    private ConcatAdapter concatAdapter;
    private RecyclerView.LayoutManager layoutManager;
    private final List<ObjectAnimator> loadingAnimators = new ArrayList<>();

    private final List<Post> allPosts = new ArrayList<>();
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        binding = FragmentPostsListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        PostViewModelFactory factory = new PostViewModelFactory(
                ServiceLocator.getInstance(requireContext()).provideGetPostsUseCase());
        viewModel = new ViewModelProvider(this, factory).get(PostViewModel.class);

        setupToolbar();
        setupRecyclerView();
        setupSwipeRefresh();
        observeViewModel();

        binding.btnLogout.setOnClickListener(v -> logout());
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadFirstPage(true));
        binding.btnRetry.setOnClickListener(v -> viewModel.loadFirstPage(true));

        viewModel.loadFirstPage(false);
    }

    /** Inflates the toolbar menu (search) and wires the search box. */
    private void setupToolbar() {
        binding.toolbar.inflateMenu(R.menu.menu_posts);

        MenuItem searchItem = binding.toolbar.getMenu().findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint(getString(R.string.search_hint));
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    currentQuery = newText != null ? newText.trim() : "";
                    applyFilter();
                    return true;
                }
            });
        }
    }

    /** Matches SwipeRefresh colors to the app theme. */
    private void setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primary, R.color.accent);
        binding.swipeRefresh.setProgressBackgroundColorSchemeResource(R.color.md_surface);
    }

    /** Wires the adapter and an infinite-scroll listener onto the RecyclerView. */
    private void setupRecyclerView() {
        adapter = new PostAdapter(this::openPostDetail);
        footerAdapter = new LoadingFooterAdapter();
        concatAdapter = new ConcatAdapter(adapter, footerAdapter);

        int spanCount = getResources().getInteger(R.integer.posts_list_span_count);
        if (spanCount > 1) {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(requireContext(), spanCount);
            gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
                @Override
                public int getSpanSize(int position) {
                    if (footerAdapter.isVisible() && position == concatAdapter.getItemCount() - 1) {
                        return spanCount;
                    }
                    return 1;
                }
            });
            layoutManager = gridLayoutManager;
        } else {
            layoutManager = new LinearLayoutManager(requireContext());
        }

        binding.recyclerPosts.setLayoutManager(layoutManager);
        binding.recyclerPosts.setAdapter(concatAdapter);

        binding.recyclerPosts.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (dy <= 0 || !currentQuery.isEmpty()) return;

                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisible = layoutManager instanceof LinearLayoutManager
                        ? ((LinearLayoutManager) layoutManager).findFirstVisibleItemPosition()
                        : ((GridLayoutManager) layoutManager).findFirstVisibleItemPosition();

                if ((visibleItemCount + firstVisible) >= totalItemCount - 2) {
                    viewModel.loadNextPage();
                }
            }
        });
    }

    /** Subscribes to {@link PostViewModel#getState()} and routes each Result variant to a handler. */
    private void observeViewModel() {
        viewModel.getState().observe(getViewLifecycleOwner(), result -> {
            if (result instanceof Result.Loading) {
                handleLoading();
            } else if (result instanceof Result.Success) {
                handleSuccess(((Result.Success<List<Post>>) result).getData());
            } else if (result instanceof Result.Error) {
                handleError(((Result.Error<List<Post>>) result).getMessage());
            }
        });

        viewModel.isLoadingMore().observe(getViewLifecycleOwner(), loading ->
                footerAdapter.setVisible(Boolean.TRUE.equals(loading) && currentQuery.isEmpty()));
    }

    /** Shows the custom loading UI only on the very first load (nothing displayed yet). */
    private void handleLoading() {
        binding.swipeRefresh.setRefreshing(false);
        boolean isFirstLoad = allPosts.isEmpty();
        if (isFirstLoad) {
            binding.layoutError.setVisibility(View.GONE);
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.swipeRefresh.setVisibility(View.GONE);
            binding.shimmerContainer.setVisibility(View.VISIBLE);
            if (loadingAnimators.isEmpty()) {
                ShimmerHelper.startLoading(binding.shimmerContainer, loadingAnimators);
            }
        } else {
            binding.swipeRefresh.setRefreshing(true);
        }
    }

    /** Replaces the displayed list and re-applies the active search filter, if any. */
    private void handleSuccess(List<Post> posts) {
        stopShimmer();
        binding.swipeRefresh.setRefreshing(false);
        binding.layoutError.setVisibility(View.GONE);
        binding.swipeRefresh.setVisibility(View.VISIBLE);

        allPosts.clear();
        allPosts.addAll(posts);
        applyFilter();
    }

    /**
     * Shows a full error screen only if there is nothing else to display;
     * otherwise keeps showing the existing list and reports the error via
     * a dismissible Snackbar with a retry action.
     */
    private void handleError(String message) {
        stopShimmer();
        binding.swipeRefresh.setRefreshing(false);
        if (allPosts.isEmpty()) {
            binding.layoutError.setVisibility(View.VISIBLE);
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.swipeRefresh.setVisibility(View.GONE);
            binding.textError.setText(getString(R.string.error_network));
        } else {
            Snackbar.make(binding.getRoot(), R.string.error_network, Snackbar.LENGTH_LONG)
                    .setAction(R.string.btn_retry, v -> viewModel.loadFirstPage(true))
                    .show();
        }
    }

    /** Filters {@link #allPosts} by {@link #currentQuery} (title contains, case-insensitive). */
    private void applyFilter() {
        List<Post> filtered;
        if (currentQuery.isEmpty()) {
            filtered = allPosts;
        } else {
            filtered = new ArrayList<>();
            String lowerQuery = currentQuery.toLowerCase(Locale.getDefault());
            for (Post p : allPosts) {
                if (p.getTitle() != null && p.getTitle().toLowerCase(Locale.getDefault()).contains(lowerQuery)) {
                    filtered.add(p);
                }
            }
        }
        adapter.submitList(new ArrayList<>(filtered));

        boolean isEmpty = filtered.isEmpty();
        binding.layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.swipeRefresh.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        if (isEmpty) {
            binding.textEmptyTitle.setText(currentQuery.isEmpty()
                    ? getString(R.string.empty_state_title)
                    : getString(R.string.no_results));
        }

        footerAdapter.setVisible(Boolean.TRUE.equals(viewModel.isLoadingMore().getValue())
                && currentQuery.isEmpty());
    }

    private void stopShimmer() {
        binding.shimmerContainer.setVisibility(View.GONE);
        ShimmerHelper.stopAll(loadingAnimators);
    }

    /** Opens the detail fragment for the tapped post, with a slide transition. */
    private void openPostDetail(Post post) {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(
                        R.anim.slide_in_right, R.anim.slide_out_left,
                        R.anim.slide_in_left, R.anim.slide_out_right)
                .replace(R.id.fragment_container, PostDetailFragment.newInstance(post))
                .addToBackStack(null)
                .commit();
    }

    /** Clears the session and returns to {@link LoginActivity}, wiping the back stack. */
    private void logout() {
        new SessionManager(requireContext()).logout();
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    @Override
    public void onDestroyView() {
        stopShimmer();
        super.onDestroyView();
        binding = null;
    }
}
