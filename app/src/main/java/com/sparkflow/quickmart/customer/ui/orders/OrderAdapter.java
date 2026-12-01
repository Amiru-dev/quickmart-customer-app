package com.sparkflow.quickmart.customer.ui.orders;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.model.OrderResponse;

import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private final List<OrderResponse> orders;
    private final OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(OrderResponse order);

        void onTrackClick(OrderResponse order);
    }

    public OrderAdapter(List<OrderResponse> orders, OnOrderClickListener listener) {
        this.orders = orders;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderResponse order = orders.get(position);

        holder.tvOrderNumber.setText("Order #" + order.getOrderNumber());
        holder.tvStatus.setText(formatStatus(order.getOrderStatus()));
        holder.tvTotal.setText(String.format(Locale.getDefault(), "LKR %.2f", order.getTotalAmount()));
        holder.tvPaymentMethod.setText(order.getPaymentMethod().equals("COD") ? "Cash on Delivery" : "Paid Online");

        int itemCount = order.getItems() != null ? order.getItems().size() : 0;
        holder.tvItemCount.setText(itemCount + " item" + (itemCount != 1 ? "s" : ""));

        if (order.getOrderedAt() != null) {
            holder.tvDate.setText(order.getOrderedAt().replace("T", " ").substring(0, Math.min(16, order.getOrderedAt().length())));
        }

        // Status color
        int statusColor;
        switch (order.getOrderStatus()) {
            case "DELIVERED":
                statusColor = R.color.status_delivered;
                break;
            case "CANCELLED":
                statusColor = R.color.status_cancelled;
                break;
            case "PENDING":
                statusColor = R.color.status_pending;
                break;
            default:
                statusColor = R.color.status_confirmed;
                break;
        }
        holder.tvStatus.setTextColor(holder.itemView.getContext().getResources().getColor(statusColor, null));

        // Show track button only for active orders
        boolean isActive = !order.getOrderStatus().equals("DELIVERED") && !order.getOrderStatus().equals("CANCELLED");
        holder.btnTrack.setVisibility(isActive ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> listener.onOrderClick(order));
        holder.btnTrack.setOnClickListener(v -> listener.onTrackClick(order));

        holder.itemView.startAnimation(AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.fade_in));
    }

    private String formatStatus(String status) {
        if (status == null) return "";
        return status.replace("_", " ");
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderNumber, tvStatus, tvDate, tvItemCount, tvTotal, tvPaymentMethod;
        MaterialButton btnTrack;

        ViewHolder(View view) {
            super(view);
            tvOrderNumber = view.findViewById(R.id.tvOrderNumber);
            tvStatus = view.findViewById(R.id.tvStatus);
            tvDate = view.findViewById(R.id.tvDate);
            tvItemCount = view.findViewById(R.id.tvItemCount);
            tvTotal = view.findViewById(R.id.tvTotal);
            tvPaymentMethod = view.findViewById(R.id.tvPaymentMethod);
            btnTrack = view.findViewById(R.id.btnTrack);
        }
    }
}