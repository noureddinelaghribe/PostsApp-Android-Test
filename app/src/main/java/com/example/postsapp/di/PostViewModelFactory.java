package com.example.postsapp.di;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.postsapp.domain.GetPostsUseCase;
import com.example.postsapp.viewmodel.PostViewModel;

/**
 * Builds {@link PostViewModel} with its {@link GetPostsUseCase} dependency
 * supplied by hand. This replaces the {@code @HiltViewModel} + automatic
 * factory that Hilt would otherwise generate: since there's no DI framework
 * in this project (see {@link ServiceLocator}), the Fragment/Activity that
 * creates the ViewModel must hand it a factory that knows how to construct
 * it — this class is that factory.
 */
public class PostViewModelFactory implements ViewModelProvider.Factory {

    private final GetPostsUseCase getPostsUseCase;

    public PostViewModelFactory(GetPostsUseCase getPostsUseCase) {
        this.getPostsUseCase = getPostsUseCase;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(PostViewModel.class)) {
            return (T) new PostViewModel(getPostsUseCase);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
