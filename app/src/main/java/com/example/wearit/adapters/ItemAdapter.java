package com.example.wearit.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wearit.R;
import com.example.wearit.models.ClothingItem;

import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ViewHolder> {

    private List<ClothingItem> itemList;
    private LayoutInflater inflater;
    private OnItemSelectedListener onItemSelectedListener;
    private boolean showCheckboxes = true; // Default to true, for backward compatibility
    private OnItemClickedListener onItemClickedListener;
    public interface OnItemSelectedListener {
        void onItemSelected();
    }
    public interface OnItemClickedListener {
        void onItemClicked(ClothingItem item);
    }

    // Existing constructor (maintains backward compatibility)
    public ItemAdapter(Context context, List<ClothingItem> itemList, OnItemSelectedListener listener) {
        this(context, itemList, listener, true);  // Default: show checkboxes
    }
    public ItemAdapter(Context context, List<ClothingItem> itemList, OnItemClickedListener clickListener, boolean showCheckboxes) {
        this.inflater = LayoutInflater.from(context);
        this.itemList = itemList;
        this.onItemClickedListener = clickListener;
        this.showCheckboxes = showCheckboxes;
    }
    // New constructor with checkbox visibility control
    public ItemAdapter(Context context, List<ClothingItem> itemList, OnItemSelectedListener listener, boolean showCheckboxes) {
        this.inflater = LayoutInflater.from(context);
        this.itemList = itemList;
        this.onItemSelectedListener = listener;
        this.showCheckboxes = showCheckboxes;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.item_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ClothingItem item = itemList.get(position);
        holder.title.setText(item.getName());
        holder.category.setText(item.getCategory());
        

        // Handle checkbox visibility and functionality
        if (showCheckboxes) {
            holder.checkBox.setVisibility(View.VISIBLE);
            holder.checkBox.setChecked(item.isSelected());
            holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                item.setSelected(isChecked);
                if (onItemSelectedListener != null) {
                    onItemSelectedListener.onItemSelected();
                }
            });
        } else {
            holder.checkBox.setVisibility(View.GONE);
            holder.itemView.setOnClickListener(v -> {
                if (onItemClickedListener != null) {
                    onItemClickedListener.onItemClicked(item);
                }
            });
        }

        // Existing image loading logic (unchanged)
        byte[] imageBytes = item.getImage();
        if (imageBytes != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
            holder.image.setImageBitmap(bitmap);
        }
    }

    public void updateItemList(List<ClothingItem> newItems) {
        this.itemList = newItems;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, category;
        ImageView image;
        CheckBox checkBox;

        ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.item_name);
            image = itemView.findViewById(R.id.item_image);
            category = itemView.findViewById(R.id.itemCategory);
            checkBox = itemView.findViewById(R.id.item_checkbox);
        }
    }
}
