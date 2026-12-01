package com.sparkflow.quickmart.customer.ui.product;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.model.RatingResponse;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ViewHolder> {

    private final List<RatingResponse> reviews;

    public ReviewAdapter(List<RatingResponse> reviews) {
        this.reviews = reviews;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RatingResponse review = reviews.get(position);

        holder.tvUserName.setText(review.getUserName());
        holder.tvRating.setText(String.valueOf(review.getRating()));

        if (review.getReview() != null && !review.getReview().isEmpty()) {
            holder.tvReview.setText(review.getReview());
            holder.tvReview.setVisibility(View.VISIBLE);
        } else {
            holder.tvReview.setVisibility(View.GONE);
        }

        if (review.getCreatedAt() != null) {
            holder.tvDate.setText(review.getCreatedAt().substring(0, Math.min(10, review.getCreatedAt().length())));
        }

        if (review.getUserProfileImage() != null) {
            Glide.with(holder.itemView.getContext())
                    .load(review.getUserProfileImage())
                    .placeholder(R.drawable.ic_profile)
                    .into(holder.ivUserImage);
        }
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CircleImageView ivUserImage;
        TextView tvUserName, tvDate, tvRating, tvReview;

        ViewHolder(View view) {
            super(view);
            ivUserImage = view.findViewById(R.id.ivUserImage);
            tvUserName = view.findViewById(R.id.tvUserName);
            tvDate = view.findViewById(R.id.tvDate);
            tvRating = view.findViewById(R.id.tvRating);
            tvReview = view.findViewById(R.id.tvReview);
        }
    }
}