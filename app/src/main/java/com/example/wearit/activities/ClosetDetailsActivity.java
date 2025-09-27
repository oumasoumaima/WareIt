package com.example.wearit.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wearit.R;
import com.example.wearit.adapters.ItemAdapter;
import com.example.wearit.models.Closet;
import com.example.wearit.models.ClosetClothingItem;
import com.example.wearit.models.ClothingItem;
import com.example.wearit.activities.ClosetViewModel;
import com.example.wearit.activities.database.AppDatabase;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class ClosetDetailsActivity extends AppCompatActivity {
    private ClosetViewModel viewModel;
    private int closetId;
    private ArrayList<ClothingItem> selectedItems = new ArrayList<>(); // Liste des items sélectionnés

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_closet_details);

        AppDatabase appDatabase = AppDatabase.getInstance(getApplicationContext());

        // Récupérer les données de l'intent
        closetId = getIntent().getIntExtra("closet_id", -1);
        Toast.makeText(this, "Closet ID: " + closetId, Toast.LENGTH_SHORT).show();

        if (closetId == -1) {
            // Show a Toast instead of Log for the invalid closet ID
            Toast.makeText(this, "Invalid closet ID passed", Toast.LENGTH_LONG).show();
            return;
        }// ID du placard
        ArrayList<Integer> selectedItemIds = getIntent().getIntegerArrayListExtra("selected_item_ids"); // IDs des items

        // Récupérer l'image de couverture du placard
        Executors.newSingleThreadExecutor().execute(() -> {
            Closet closet = appDatabase.closetDao().getClosetById(closetId); // Récupérer le placard par ID
            if (closet != null) {
                String coverImageUriString = closet.getCoverImageUri(); // URI de l'image de couverture
                if (coverImageUriString != null) {
                    Uri coverImageUri = Uri.parse(coverImageUriString);
                    runOnUiThread(() -> {
                        // Mettre à jour l'ImageView avec l'image de couverture
                        ImageView coverImageView = findViewById(R.id.coverImage);
                        coverImageView.setImageURI(coverImageUri);
                    });
                }
            }
        });
        // Si on a des IDs d'items, on les récupère depuis la base de données
        if (selectedItemIds != null && !selectedItemIds.isEmpty()) {
            Executors.newSingleThreadExecutor().execute(() -> {
                List<ClothingItem> items = new ArrayList<>();
                for (int id : selectedItemIds) {
                    ClothingItem item = appDatabase.clothingItemDao().getItemById(id); // Récupérer chaque item par ID
                    if (item != null) {
                        items.add(item); // Ajouter l'item à la liste
                    }
                }

                // Mise à jour de la UI avec les items récupérés
                runOnUiThread(() -> {
                    selectedItems.addAll(items); // Ajouter les items récupérés à la liste sélectionnée
                    Button addButton = findViewById(R.id.button_add_items);
                    addButton.setText("Add " + selectedItems.size() + " items");

                    // Adapter les items récupérés à la RecyclerView
                    RecyclerView recyclerView = findViewById(R.id.recyclerViewItems);
                    recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
                    ItemAdapter adapter = new ItemAdapter(
                            this,
                            selectedItems, // Utiliser la liste des items récupérés
                            (ClothingItem item) -> {
                                if (selectedItems.contains(item)) {
                                    selectedItems.remove(item); // Si l'item est déjà sélectionné, le retirer
                                } else {
                                    selectedItems.add(item); // Sinon, l'ajouter à la sélection
                                }
                                addButton.setText("Add " + selectedItems.size() + " items");
                            },
                            false
                    );
                    recyclerView.setAdapter(adapter); // Mettre à jour l'adaptateur
                });
            });
        }

        // Quand le bouton "Add Items" est cliqué, on ajoute les items au placard
        findViewById(R.id.button_add_items).setOnClickListener(v -> {
            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "No items to add", Toast.LENGTH_SHORT).show();
                return;
            }

            Executors.newSingleThreadExecutor().execute(() -> {
                try {
                    // Verify the closet exists first
                    Closet closet = appDatabase.closetDao().getClosetById(closetId);
                    if (closet == null) {
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Error: Closet not found", Toast.LENGTH_LONG).show();
                        });
                        return;
                    }

                    // Add items within a transaction
                    appDatabase.runInTransaction(() -> {
                        for (ClothingItem item : selectedItems) {
                            ClosetClothingItem crossRef = new ClosetClothingItem(closetId, item.getId());

                            crossRef.setClosetId(closetId);
                            crossRef.setClothingItemId(item.getId());
                            appDatabase.closetDao().insertClosetClothingItem(crossRef);


                            runOnUiThread(() -> {
                                Toast.makeText(this, "Inserted closet-item relation", Toast.LENGTH_SHORT).show();
                            });

                        }
                    });

                    runOnUiThread(() -> {
                        Toast.makeText(this,
                                selectedItems.size() + " items added to closet",
                                Toast.LENGTH_LONG).show();

                        Intent intent = new Intent();
                        intent.putExtra("closet_id", closetId);
                        setResult(RESULT_OK, intent);

                        Intent testHomeIntent = new Intent(ClosetDetailsActivity.this, HomeActivity.class);
                        testHomeIntent.putExtra("closet_id", closetId);
                        startActivity(testHomeIntent);
                        finish();
                    });
                } catch (Exception e) {
                    Log.e("DB_ERROR", "Error adding items to closet", e);
                    runOnUiThread(() -> {
                        Toast.makeText(this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
                }
            });
        });
    }
    }


