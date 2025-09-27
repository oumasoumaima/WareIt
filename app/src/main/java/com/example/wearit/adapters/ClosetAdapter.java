package com.example.wearit.adapters;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wearit.R;
import com.example.wearit.activities.ClosetItemsActivity;
import com.example.wearit.activities.database.AppDatabase;
import com.example.wearit.models.Closet;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.List;
import java.util.concurrent.Executors;

public class ClosetAdapter extends RecyclerView.Adapter<ClosetAdapter.ClosetViewHolder> {
    private List<Closet> closetList;
    private Context context;
    private AppDatabase db;
    private Handler mainHandler;

    public ClosetAdapter(List<Closet> closetList, Context context) {
        this.closetList = closetList;
        this.context = context;
        this.db = AppDatabase.getInstance(context);
        this.mainHandler = new Handler(Looper.getMainLooper());


    }

    public void updateClosets(List<Closet> newClosets) {
        this.closetList = newClosets;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ClosetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.closet_card, parent, false);
        return new ClosetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClosetViewHolder holder, int position) {
        Closet closet = closetList.get(position);

        holder.closetName.setText(closet.getName());
        //holder.itemCount.setText(closet.getItemCount() + " items");

        updateItemCount(holder, closet.getId());

        // Load image from local storage if available
        if (closet.getCoverImageUri() != null && !closet.getCoverImageUri().isEmpty()) {
            try {
                Picasso.get()
                        .load(new File(closet.getCoverImageUri()))
                        .placeholder(R.drawable.ic_closet)
                        .error(R.drawable.ic_closet)
                        .into(holder.closetImage);
            } catch (Exception e) {
                holder.closetImage.setImageResource(R.drawable.ic_closet);
                Log.e("ClosetAdapter", "Error loading image", e);
            }
        } else {
            holder.closetImage.setImageResource(R.drawable.ic_closet);
        }
        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, ClosetItemsActivity.class);
            intent.putExtra("closet_id", closet.getId());
            intent.putExtra("closet_name", closet.getName());
            context.startActivity(intent);
        });
       /* // Set click listener if needed
        holder.itemView.setOnClickListener(v -> {
            // Handle closet click
            Intent intent = new Intent(context, ClosetDetailsActivity.class);
            intent.putExtra("closet_id", closet.getId());
            context.startActivity(intent);
        });*/

        holder.deleteIcon.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(context)
                    .setTitle("Delete Closet")
                    .setMessage("Are you sure you want to delete this closet?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        // Supprimer de la base de données en arrière-plan
                        Executors.newSingleThreadExecutor().execute(() -> {
                            db.closetDao().deleteCloset(closet); // méthode que tu dois créer dans ClosetDao
                            // Supprimer de la liste
                            closetList.remove(position);
                            mainHandler.post(() -> notifyItemRemoved(position));
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

    }

    private void updateItemCount(ClosetViewHolder holder, int closetId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            int count = db.closetDao().getClothingItemCountForCloset(closetId);

            // Update UI using the main handler
            mainHandler.post(() -> {
                holder.itemCount.setText(count + " items");
            });
        });
    }
    @Override
    public int getItemCount() {
        return closetList != null ? closetList.size() : 0;
    }

    public static class ClosetViewHolder extends RecyclerView.ViewHolder {
        ImageView closetImage;
        TextView closetName;
        TextView itemCount;
        ImageView deleteIcon;

        public ClosetViewHolder(@NonNull View itemView) {
            super(itemView);
            closetImage = itemView.findViewById(R.id.closet_image);
            closetName = itemView.findViewById(R.id.closet_name);
            itemCount = itemView.findViewById(R.id.item_count);
            deleteIcon = itemView.findViewById(R.id.delete_icon);
        }
    }
}