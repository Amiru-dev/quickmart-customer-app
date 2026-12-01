package com.sparkflow.quickmart.customer.ui.wishlist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.model.ProductResponse;

import java.util.List;
import java.util.Locale;

public class WishlistAdapter extends RecyclerView.Adapter<WishlistAdapter.ViewHolder> {

    private final List<ProductResponse> items;
    private final WishlistListener listener;

    public interface WishlistListener {
        void onProductClick(ProductResponse product);

        void onRemoveClick(ProductResponse product, int position);

        void onAddToCartClick(ProductResponse product);
    }

    public WishlistAdapter(List<ProductResponse> items, WishlistListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_wishlist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductResponse product = items.get(position);

        holder.tvName.setText(product.getName());
        holder.tvPrice.setText(String.format(Locale.getDefault(), "LKR %.2f", product.getEffectivePrice()));

        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(product.getImageUrl())
                    .placeholder(R.color.background)
                    .into(holder.ivProduct);
        }

        holder.itemView.setOnClickListener(v -> listener.onProductClick(product));

        holder.ivRemove.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(v.getContext(), R.anim.scale_up));
            listener.onRemoveClick(product, holder.getAdapterPosition());
        });

        holder.btnMoveToCart.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(v.getContext(), R.anim.bounce));
            listener.onAddToCartClick(product);
        });

        holder.itemView.startAnimation(AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.fade_in));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct, ivRemove;
        TextView tvName, tvPrice;
        MaterialButton btnMoveToCart;

        ViewHolder(View view) {
            super(view);
            ivProduct = view.findViewById(R.id.ivProduct);
            ivRemove = view.findViewById(R.id.ivRemove);
            tvName = view.findViewById(R.id.tvProductName);
            tvPrice = view.findViewById(R.id.tvPrice);
            btnMoveToCart = view.findViewById(R.id.btnMoveToCart);
        }
    }
}