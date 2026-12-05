package com.walerider.nnmobileapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.walerider.nnmobileapp.data.Position;

import java.util.List;
/**
 * RecyclerView adapter for the favorites list.
 */
public class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.ViewHolder> {

    interface OnItemClickListener {
        void onItemClick(Position position);
    }

    private final List<Position> positions;
    private final OnItemClickListener clickListener;

    public FavoritesAdapter(List<Position> positions, OnItemClickListener clickListener) {
        this.positions = positions;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.favorite_rec_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Position item = positions.get(position);
        holder.titleView.setText(item.getTitle());
        holder.addressView.setText(item.getAddress());
        holder.imageView.setImageResource(item.getPhotoResId());
        holder.itemView.setOnClickListener(v -> clickListener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return positions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView imageView;
        final TextView titleView;
        final TextView addressView;

        ViewHolder(View view) {
            super(view);
            imageView = view.findViewById(R.id.image);
            titleView = view.findViewById(R.id.title);
            addressView = view.findViewById(R.id.address);
        }
    }
}
