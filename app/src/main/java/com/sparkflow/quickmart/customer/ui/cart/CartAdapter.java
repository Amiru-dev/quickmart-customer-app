package com.sparkflow.quickmart.customer.ui.cart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.model.CartResponse;

import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private final List<CartResponse.CartItemResponse> items;
    private final CartActionListener listener;

    public interface CartActionListener {
        void onQuantityChanged(long productId, int newQuantity);

        void onItemRemoved(long productId);
    }

    public CartAdapter(List<CartResponse.CartItemResponse> items, CartActionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartResponse.CartItemResponse item = items.get(position);

        holder.tvName.setText(item.getProductName());
        holder.tvPrice.setText(String.format(Locale.getDefault(), "LKR %.2f", item.getSubtotal()));
        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));

        if (item.getProductImageUrl() != null) {
            Glide.with(holder.itemView.getContext())
                    .load(item.getProductImageUrl())
                    .placeholder(R.color.background)
                    .into(holder.ivProduct);
        }

        holder.btnPlus.setOnClickListener(v -> {
            if (item.getQuantity() < item.getStockQuantity()) {
                listener.onQuantityChanged(item.getProductId(), item.getQuantity() + 1);
            }
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                listener.onQuantityChanged(item.getProductId(), item.getQuantity() - 1);
            }
        });

        holder.ivDelete.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(v.getContext(), R.anim.scale_up));
            listener.onItemRemoved(item.getProductId());
        });

        holder.itemView.startAnimation(AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.fade_in));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct, btnPlus, btnMinus, ivDelete;
        TextView tvName, tvPrice, tvQuantity;

        ViewHolder(View view) {
            super(view);
            ivProduct = view.findViewById(R.id.ivProduct);
            tvName = view.findViewById(R.id.tvProductName);
            tvPrice = view.findViewById(R.id.tvPrice);
            tvQuantity = view.findViewById(R.id.tvQuantity);
            btnPlus = view.findViewById(R.id.btnPlus);
            btnMinus = view.findViewById(R.id.btnMinus);
            ivDelete = view.findViewById(R.id.ivDelete);
        }
    }
}