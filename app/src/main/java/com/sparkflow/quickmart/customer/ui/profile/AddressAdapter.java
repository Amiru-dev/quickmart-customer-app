package com.sparkflow.quickmart.customer.ui.profile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.model.AddressResponse;

import java.util.List;

public class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.ViewHolder> {

    private final List<AddressResponse> addresses;
    private final AddressActionListener listener;

    public interface AddressActionListener {
        void onDeleteClick(AddressResponse address, int position);

        void onAddressClick(AddressResponse address);
    }

    public AddressAdapter(List<AddressResponse> addresses, AddressActionListener listener) {
        this.addresses = addresses;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_address, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AddressResponse address = addresses.get(position);

        holder.tvLabel.setText(address.getLabel() != null ? address.getLabel() : "Address");
        holder.tvAddress.setText(address.getAddressLine());
        holder.tvCity.setText(address.getCity() != null ? address.getCity() : "");
        holder.tvDefault.setVisibility(address.isDefault() ? View.VISIBLE : View.GONE);

        holder.ivDelete.setOnClickListener(v -> listener.onDeleteClick(address, holder.getAdapterPosition()));
        holder.itemView.setOnClickListener(v -> listener.onAddressClick(address));
    }

    @Override
    public int getItemCount() {
        return addresses.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvLabel, tvAddress, tvCity, tvDefault;
        ImageView ivDelete;

        ViewHolder(View view) {
            super(view);
            tvLabel = view.findViewById(R.id.tvLabel);
            tvAddress = view.findViewById(R.id.tvAddress);
            tvCity = view.findViewById(R.id.tvCity);
            tvDefault = view.findViewById(R.id.tvDefault);
            ivDelete = view.findViewById(R.id.ivDelete);
        }
    }
}