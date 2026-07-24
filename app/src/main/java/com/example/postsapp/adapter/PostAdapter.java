package com.example.postsapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.postsapp.databinding.ItemPostBinding;
import com.example.postsapp.model.Post;

/**
 * RecyclerView adapter displaying Post titles. Uses ListAdapter + DiffUtil
 * so updates (new pages, refreshes) only re-bind the rows that actually
 * changed instead of rebinding the whole list.
 */
public class PostAdapter extends ListAdapter<Post, PostAdapter.PostViewHolder> {

    /** Notifies the caller when a row is tapped. */
    public interface OnPostClickListener {
        void onPostClick(Post post);
    }

    private final OnPostClickListener listener;

    private static final DiffUtil.ItemCallback<Post> DIFF_CALLBACK = new DiffUtil.ItemCallback<Post>() {
        @Override
        public boolean areItemsTheSame(@NonNull Post oldItem, @NonNull Post newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Post oldItem, @NonNull Post newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getBody().equals(newItem.getBody());
        }
    };

    /** @param listener called whenever a row is tapped */
    public PostAdapter(OnPostClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPostBinding binding = ItemPostBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PostViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    /** Holds the view-binding for a single row (just the title, per the spec). */
    static class PostViewHolder extends RecyclerView.ViewHolder {
        private final ItemPostBinding binding;

        PostViewHolder(ItemPostBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /** Binds the post's title and the row's click listener. */
        void bind(Post post, OnPostClickListener listener) {
            binding.textTitle.setText(post.getTitle());
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPostClick(post);
                }
            });
        }
    }
}
