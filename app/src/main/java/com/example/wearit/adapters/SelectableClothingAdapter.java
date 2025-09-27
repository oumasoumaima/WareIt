package com.example.wearit.adapters;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckedTextView;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wearit.models.ClothingItem;
import com.example.wearit.models.SelectableClothingItem;
import com.example.wearit.R;

import java.util.ArrayList;
import java.util.List;

public class SelectableClothingAdapter extends RecyclerView.Adapter<SelectableClothingAdapter.ViewHolder> {

    private final List<SelectableClothingItem> items;

    public SelectableClothingAdapter(List<SelectableClothingItem> items) {
        this.items = items;
    }

    public List<SelectableClothingItem> getSelectedItems() {
        List<SelectableClothingItem> selected = new ArrayList<>();
        for (SelectableClothingItem i : items) {
            if (i.isSelected()) {
                selected.add(i);
            }
        }
        return selected;
    }
    // Method to add a new item and notify the adapter
    public void addItem(SelectableClothingItem newItem) {
        items.add(newItem);
        notifyItemInserted(items.size() - 1); // Notify the adapter that a new item has been inserted
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Create your own custom layout with a CheckedTextView
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_selectable_clothing, parent, false); // layout personnalisé requis
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SelectableClothingItem selectable = items.get(position);
        ClothingItem item = selectable.getItem();

        holder.checkedTextView.setText(item.getName());
        holder.checkedTextView.setChecked(selectable.isSelected());
        // Set the image from byte array if available
        byte[] imageData = item.getImage();
        if (imageData != null && imageData.length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(imageData, 0, imageData.length);
            holder.itemImage.setImageBitmap(bitmap);
        }
        holder.checkedTextView.setOnClickListener(v -> {
            boolean newState = !holder.checkedTextView.isChecked();
            holder.checkedTextView.setChecked(newState);
            selectable.setSelected(newState);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CheckedTextView checkedTextView;
        ImageView itemImage;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            checkedTextView = itemView.findViewById(R.id.checkedTextView);
            itemImage = itemView.findViewById(R.id.imageViewClothing);
        }
    }

}
