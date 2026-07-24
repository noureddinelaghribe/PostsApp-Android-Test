package com.example.postsapp.adapter;

import android.animation.ObjectAnimator;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.postsapp.R;
import com.example.postsapp.databinding.ItemLoadingFooterBinding;
import com.example.postsapp.utils.ShimmerHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Single-row footer shown at the bottom of the posts list while the next
 * pagination page is being fetched. Uses pulsing dots and a fade-in entry.
 */
public class LoadingFooterAdapter extends RecyclerView.Adapter<LoadingFooterAdapter.FooterViewHolder> {

    private boolean visible = false;

    public void setVisible(boolean visible) {
        if (this.visible == visible) {
            return;
        }
        this.visible = visible;
        if (visible) {
            notifyItemInserted(0);
        } else {
            notifyItemRemoved(0);
        }
    }

    public boolean isVisible() {
        return visible;
    }

    @Override
    public int getItemCount() {
        return visible ? 1 : 0;
    }

    @NonNull
    @Override
    public FooterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLoadingFooterBinding binding = ItemLoadingFooterBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new FooterViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FooterViewHolder holder, int position) {
        holder.bind();
    }

    @Override
    public void onViewRecycled(@NonNull FooterViewHolder holder) {
        holder.stopAnimations();
        super.onViewRecycled(holder);
    }

    static class FooterViewHolder extends RecyclerView.ViewHolder {
        private final ItemLoadingFooterBinding binding;
        private final List<ObjectAnimator> dotAnimators = new ArrayList<>();

        FooterViewHolder(ItemLoadingFooterBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind() {
            stopAnimations();
            binding.getRoot().startAnimation(
                    AnimationUtils.loadAnimation(binding.getRoot().getContext(), R.anim.fade_in));
            dotAnimators.addAll(ShimmerHelper.startDotPulse(
                    binding.dotLoading1,
                    binding.dotLoading2,
                    binding.dotLoading3));
        }

        void stopAnimations() {
            ShimmerHelper.stopAll(dotAnimators);
        }
    }
}
