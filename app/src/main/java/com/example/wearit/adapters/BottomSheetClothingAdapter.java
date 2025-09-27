package com.example.wearit.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wearit.R;
import com.example.wearit.models.ClothingItem;

import java.util.ArrayList;
import java.util.List;

public class BottomSheetClothingAdapter extends RecyclerView.Adapter<BottomSheetClothingAdapter.ClothingViewHolder> {

    private final Context context;
    private final List<ClothingItem> clothingItems;
    private final OnSelectionChangedListener selectionListener;

    public interface OnSelectionChangedListener {
        void onSelectionChanged();
    }

    public BottomSheetClothingAdapter(Context context, List<ClothingItem> clothingItems,
                                      OnSelectionChangedListener listener) {
        this.context = context;
        this.clothingItems = clothingItems;
        this.selectionListener = listener;
    }

    @NonNull
    @Override
    public ClothingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_row, parent, false);
        return new ClothingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClothingViewHolder holder, int position) {
        ClothingItem item = clothingItems.get(position);

        // Debug toast (à retirer en production)
        Toast.makeText(context, "Affichage: " + item.getName(), Toast.LENGTH_SHORT).show();

        holder.bind(item, selectionListener);
    }

    @Override
    public int getItemCount() {
        return clothingItems.size();
    }

    public List<ClothingItem> getSelectedItems() {
        List<ClothingItem> selected = new ArrayList<>();
        for (ClothingItem item : clothingItems) {
            if (item.isSelected()) {
                selected.add(item);
            }
        }
        return selected;
    }

    public static class ClothingViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameTextView;
        private final ImageView imageView;
        private final CheckBox checkBox;

        public ClothingViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.item_name);
            imageView = itemView.findViewById(R.id.item_image);
            checkBox = itemView.findViewById(R.id.item_checkbox);
        }

        public void bind(ClothingItem item, OnSelectionChangedListener listener) {
            nameTextView.setText(item.getName());
            checkBox.setChecked(item.isSelected());

            itemView.setOnClickListener(v -> {
                toggleSelection(item);
                listener.onSelectionChanged();
            });

            checkBox.setOnClickListener(v -> {
                toggleSelection(item);
                listener.onSelectionChanged();
            });
        }

        private void toggleSelection(ClothingItem item) {
            boolean newState = !item.isSelected();
            item.setSelected(newState);
            checkBox.setChecked(newState);
        }
    }
}