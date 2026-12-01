package com.sparkflow.quickmart.customer.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.model.BannerResponse;

import java.util.List;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.ViewHolder> {

    private final List<BannerResponse> banners;

    public BannerAdapter(List<BannerResponse> banners) {
        this.banners = banners;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_banner, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BannerResponse banner = banners.get(position);

        if (banner.getTitle() != null) {
            holder.tvTitle.setText(banner.getTitle());
            holder.tvTitle.setVisibility(View.VISIBLE);
        } else {
            holder.tvTitle.setVisibility(View.GONE);
        }

        if (banner.getImageUrl() != null && !banner.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(banner.getImageUrl())
                    .placeholder(R.color.primary_light)
                    .transform(new RoundedCorners(24))
                    .into(holder.ivBanner);
        }
    }

    @Override
    public int getItemCount() {
        return banners.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivBanner;
        TextView tvTitle;

        ViewHolder(View view) {
            super(view);
            ivBanner = view.findViewById(R.id.ivBanner);
            tvTitle = view.findViewById(R.id.tvBannerTitle);
        }
    }
}