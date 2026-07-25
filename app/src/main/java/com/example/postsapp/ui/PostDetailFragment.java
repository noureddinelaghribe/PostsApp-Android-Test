package com.example.postsapp.ui;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.example.postsapp.R;
import com.example.postsapp.databinding.FragmentPostDetailBinding;
import com.example.postsapp.model.Post;

/**
 * Full-page fragment displaying the title and body of a single post.
 * <p>
 * Only the two strings it needs are passed in via {@link #newInstance(Post)}
 * (not the whole {@link Post}), since that's all this screen displays and
 * it keeps the Bundle small and Parcelable-free.
 */
public class PostDetailFragment extends Fragment {

    private static final String ARG_TITLE = "arg_title";
    private static final String ARG_BODY = "arg_body";

    private FragmentPostDetailBinding binding;

    /** Creates a new instance pre-loaded with the given post's title and body. */
    public static PostDetailFragment newInstance(Post post) {
        PostDetailFragment fragment = new PostDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TITLE, post.getTitle());
        args.putString(ARG_BODY, post.getBody());
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        binding = FragmentPostDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        if (args != null) {
            binding.textDetailTitle.setText(args.getString(ARG_TITLE));
            binding.textDetailBody.setText(args.getString(ARG_BODY));
        }

        setupToolbarBrand();

        // Toolbar back arrow pops the back stack, same as the system Back button.
        binding.toolbar.setNavigationOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());
    }

    /** Logo + app name sit in the toolbar next to the back arrow. */
    private void setupToolbarBrand() {
        View brandView = LayoutInflater.from(requireContext())
                .inflate(R.layout.view_toolbar_brand, binding.toolbar, false);
        Toolbar.LayoutParams params = new Toolbar.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        params.gravity = Gravity.CENTER_VERTICAL;
        binding.toolbar.addView(brandView, params);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // avoid leaking the view binding past the fragment's view lifecycle
    }
}
