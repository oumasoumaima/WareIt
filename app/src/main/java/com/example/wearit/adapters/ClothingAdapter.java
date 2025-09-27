package com.example.wearit.adapters;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wearit.R;
import com.example.wearit.activities.ClosetViewModel;
import com.example.wearit.models.ClothingItem;

import java.util.List;

public class ClothingAdapter extends RecyclerView.Adapter<ClothingAdapter.ClothingViewHolder> {

    public interface OnItemInteractionListener {
        void onItemClick(ClothingItem item, int position, View itemView);
        void onItemUpdate(ClothingItem item, int position);
    }

    private List<ClothingItem> clothingItems;
    private OnItemInteractionListener listener;
    private ClosetViewModel closetViewModel;
    public ClothingAdapter(List<ClothingItem> items, ClosetViewModel viewModel, OnItemInteractionListener listener) {
        this.clothingItems = items;
        this.closetViewModel = viewModel;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ClothingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_clothing, parent, false);
        return new ClothingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClothingViewHolder holder, int position) {
        ClothingItem item = clothingItems.get(position);
        holder.bind(item, position);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item, position, v);
            }

            // Trigger the shaking animation and show the delete/update buttons
            holder.startShaking();
            holder.showDeleteUpdateButtons();
        });
    }

    @Override
    public int getItemCount() {
        return clothingItems.size();
    }

    class ClothingViewHolder extends RecyclerView.ViewHolder {

        ImageView clothingImage;
        TextView clothingName;
        View deleteButton, updateButton;
        boolean isShaking = false;
        private static final int SHAKE_DURATION = 500;

        public ClothingViewHolder(View itemView) {
            super(itemView);
            clothingImage = itemView.findViewById(R.id.clothing_image);
            clothingName = itemView.findViewById(R.id.clothing_name);
            deleteButton = itemView.findViewById(R.id.delete_button);
            updateButton = itemView.findViewById(R.id.update_button);
        }

        public void bind(ClothingItem item, int position) {
            if (item.getImage() != null) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(item.getImage(), 0, item.getImage().length);
                clothingImage.setImageBitmap(bitmap);
            } else {
                clothingImage.setImageResource(R.drawable.ic_default_image);
            }

            clothingName.setText(item.getName());

            // Delete button logic
            deleteButton.setOnClickListener(v -> {
                int currentPosition = getAdapterPosition();
                if (currentPosition != RecyclerView.NO_POSITION) {
                    ClothingItem itemToDelete = clothingItems.get(currentPosition);

                    // Remove from Room
                    closetViewModel.deleteClothingItem(itemToDelete);

                    // Remove from list and notify adapter
                    clothingItems.remove(currentPosition);
                    notifyItemRemoved(currentPosition);

                    Toast.makeText(itemView.getContext(), "Item deleted", Toast.LENGTH_SHORT).show();
                }
            });


            // Update button logic
            updateButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemUpdate(item, getAdapterPosition());
                }
            });
        }

        public void startShaking() {
            if (!isShaking) {
                isShaking = true;
                itemView.animate().rotationBy(10f).setDuration(SHAKE_DURATION).withEndAction(() -> {
                    itemView.animate().rotationBy(-10f).setDuration(SHAKE_DURATION).withEndAction(() -> isShaking = false);
                }).start();
            }
        }

        public void showDeleteUpdateButtons() {
            deleteButton.setVisibility(View.VISIBLE);
            updateButton.setVisibility(View.VISIBLE);

            new Handler().postDelayed(() -> {
                deleteButton.setVisibility(View.GONE);
                updateButton.setVisibility(View.GONE);
            }, 2000); // 2 seconds delay
        }
    }
}
