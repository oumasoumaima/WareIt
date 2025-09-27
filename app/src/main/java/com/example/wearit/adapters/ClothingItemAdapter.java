package com.example.wearit.adapters;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wearit.R;
import com.example.wearit.activities.database.AppDatabase;
import com.example.wearit.dao.ClosetDao;
import com.example.wearit.models.ClothingItem;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class ClothingItemAdapter extends RecyclerView.Adapter<ClothingItemAdapter.ClothingViewHolder> {

    private final Context context;
    private List<ClothingItem> displayedItems; // Items actuellement affichés
    private List<ClothingItem> allItems;      // Tous les items (non filtrés)
    private final OnSelectionChangedListener selectionChangedListener;
    private boolean isGridMode;
    private ClosetDao closetDao;
    private int currentClosetId = -1;

    public interface OnSelectionChangedListener {
        void onSelectionChanged();
    }

    // Constructeur principal
    public ClothingItemAdapter(Context context, List<ClothingItem> clothingItemList,
                               OnSelectionChangedListener listener) {
        this(context, clothingItemList, listener, false);
    }

    // Constructeur avec mode grid
    public ClothingItemAdapter(Context context, List<ClothingItem> clothingItemList,
                               OnSelectionChangedListener listener, boolean isGridMode) {
        this.context = context;
        this.allItems = new ArrayList<>(clothingItemList); // Copie de la liste originale
        this.displayedItems = new ArrayList<>(clothingItemList); // Liste affichée initialement
        this.selectionChangedListener = listener;
        this.isGridMode = isGridMode;
        this.closetDao = AppDatabase.getInstance(context).closetDao();

        Log.d("ADAPTER_INIT", "Adapter créé avec " + allItems.size() + " items");
    }

    @NonNull
    @Override
    public ClothingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_layout, parent, false);
        return new ClothingViewHolder(view, isGridMode);
    }

    @Override
    public void onBindViewHolder(@NonNull ClothingViewHolder holder, int position) {
        ClothingItem item = displayedItems.get(position);

        if (item == null) {
            Log.e("BIND_ERROR", "Item null à la position " + position);
            return;
        }

        // Affichage des données
        holder.nameTextView.setText(item.getName());

        // Gestion de l'image
        byte[] imageData = item.getImage();
        if (imageData != null && imageData.length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(imageData, 0, imageData.length);
            holder.imageView.setImageBitmap(bitmap);
        } else {
            holder.imageView.setImageResource(R.drawable.ic_closet);
        }

        // Gestion du mode liste avec checkbox
        if (!isGridMode && holder.checkBox != null) {
            holder.checkBox.setChecked(item.isSelected());
            holder.itemView.setOnClickListener(v -> {
                item.setSelected(!item.isSelected());
                holder.checkBox.setChecked(item.isSelected());
                if (selectionChangedListener != null) {
                    selectionChangedListener.onSelectionChanged();
                }
            });
        }

        // Gestion du bouton delete
        holder.deleteButton.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION) {
                removeItemFromCloset(adapterPosition);
            }
        });
    }

    @Override
    public int getItemCount() {
        return displayedItems.size();
    }

    // Méthode pour mettre à jour les données
    public void updateItems(List<ClothingItem> newItems) {
        this.allItems = new ArrayList<>(newItems);
        this.displayedItems = new ArrayList<>(newItems);
        notifyDataSetChanged();

        Log.d("UPDATE_ITEMS", "Liste mise à jour avec " + newItems.size() + " items");
    }

    // Méthode de filtrage
    public void filterItems(String category) {
        List<ClothingItem> filteredList = new ArrayList<>();

        if ("All".equalsIgnoreCase(category)) {
            filteredList.addAll(allItems);
        } else {
            for (ClothingItem item : allItems) {
                if (item.getCategory() != null &&
                        item.getCategory().equalsIgnoreCase(category)) {
                    filteredList.add(item);
                }
            }
        }

        displayedItems.clear();
        displayedItems.addAll(filteredList);
        notifyDataSetChanged();

        Log.d("FILTER_APPLIED", "Filtre '" + category + "' - " + filteredList.size() + " résultats");
        Toast.makeText(context, filteredList.size() + " items trouvés", Toast.LENGTH_SHORT).show();
    }

    // Gestion de la suppression
    private void removeItemFromCloset(int position) {
        if (currentClosetId == -1) {
            Toast.makeText(context, "Closet ID non défini", Toast.LENGTH_SHORT).show();
            return;
        }

        ClothingItem itemToRemove = displayedItems.get(position);

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // Supprime de la base de données
                closetDao.removeItemFromCloset(currentClosetId, itemToRemove.getId());

                // Met à jour les listes
                allItems.remove(itemToRemove);

                ((Activity) context).runOnUiThread(() -> {
                    displayedItems.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(context, "Item supprimé", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                Log.e("DELETE_ERROR", "Erreur suppression: " + e.getMessage());
                ((Activity) context).runOnUiThread(() ->
                        Toast.makeText(context, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show());
            }
        });
    }

    public void setCurrentClosetId(int closetId) {
        this.currentClosetId = closetId;
    }

    public void setGridMode(boolean isGridMode) {
        if (this.isGridMode != isGridMode) {
            this.isGridMode = isGridMode;
            notifyDataSetChanged();
        }
    }

    // ViewHolder
    public static class ClothingViewHolder extends RecyclerView.ViewHolder {
        public final TextView nameTextView;
        public final ImageView imageView;
        public final CheckBox checkBox;
        Button deleteButton;

        public ClothingViewHolder(@NonNull View itemView, boolean isGridMode) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.item_name);
            imageView = itemView.findViewById(R.id.item_image);
            checkBox = isGridMode ? null : itemView.findViewById(R.id.item_checkbox);
            deleteButton = itemView.findViewById(R.id.delete_button2);
        }
    }
}