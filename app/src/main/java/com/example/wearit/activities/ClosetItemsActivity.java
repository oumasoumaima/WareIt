package com.example.wearit.activities;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wearit.R;
import com.example.wearit.activities.database.AppDatabase;
import com.example.wearit.adapters.ClothingItemAdapter;
import com.example.wearit.models.ClosetWithItems;
import com.example.wearit.models.ClothingItem;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class ClosetItemsActivity extends AppCompatActivity implements ClothingItemAdapter.OnSelectionChangedListener {
    private RecyclerView itemsRecyclerView;
    private TextView closetTitle, itemCountText;
    private ImageButton backButton;
    private ClothingItemAdapter adapter;
    private List<ClothingItem> clothingItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.itemcloset);

        Button addClothingButton = findViewById(R.id.add_clothing_button);


        // Récupération des données de l'intent
        int closetId = getIntent().getIntExtra("closet_id", -1);
        String closetName = getIntent().getStringExtra("closet_name");

        if (closetId == -1) {
            Toast.makeText(this, "ID de closet invalide", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        addClothingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Crée une intention pour ouvrir la page d'ajout de vêtement
                Intent intent = new Intent(ClosetItemsActivity.this,AddClothesToClosetActivity.class);
                intent.putExtra("closetId", closetId);
                startActivity(intent);
            }
        });

        // Initialisation des vues UNE SEULE FOIS
        itemsRecyclerView = findViewById(R.id.items_recyclerview);
        closetTitle = findViewById(R.id.closet_title); // Assurez-vous que cet ID existe dans votre XML
        itemCountText = findViewById(R.id.item_count_text);
        backButton = findViewById(R.id.backButton);

        // Configuration du titre
        closetTitle.setText(closetName != null ? closetName : "My Closet");

        // Configuration du RecyclerView
        GridLayoutManager layoutManager = new GridLayoutManager(this, 2); // 2 colonnes
        itemsRecyclerView.setLayoutManager(layoutManager);

        adapter = new ClothingItemAdapter(this, new ArrayList<>(), this);
        adapter.setCurrentClosetId(closetId);
        itemsRecyclerView.setAdapter(adapter);


        // Bouton retour
        backButton.setOnClickListener(v -> finish());

        // Chargement des items
        loadClosetItems(closetId);



        TextView tabAll = findViewById(R.id.tab_all); // Ajoutez ces IDs dans votre XML
        TextView tabTops = findViewById(R.id.tab_tops);
        TextView tabPants = findViewById(R.id.tab_pants);

        // Configurez le style initial (All sélectionné par défaut)
        setActiveTab(tabAll);
        adapter.filterItems("All"); // Charge tous les items au démarrage

// Configurez les listeners
        tabAll.setOnClickListener(v -> {
            adapter.filterItems("All");
            setActiveTab(tabAll);
        });

        tabTops.setOnClickListener(v -> {
            adapter.filterItems("Tops");
            setActiveTab(tabTops);
        });

        tabPants.setOnClickListener(v -> {
            adapter.filterItems("Pants");
            setActiveTab(tabPants);
        });
    }

    private void loadClosetItems(int closetId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            ClosetWithItems closetWithItems = AppDatabase.getInstance(this)
                    .closetDao()
                    .getClosetWithItemsSync(closetId);

            runOnUiThread(() -> {
                if (closetWithItems != null && closetWithItems.items != null) {
                    // UTILISEZ updateItems() au lieu de modifier la liste directement
                    adapter.updateItems(closetWithItems.items);
                    itemCountText.setText(String.format("%d items", closetWithItems.items.size()));

                    // Appliquez le filtre initial après le chargement
                    adapter.filterItems("All");
                    setActiveTab(findViewById(R.id.tab_all));

                    Log.d("LOAD_ITEMS", "Items chargés: " + closetWithItems.items.size());
                } else {
                    Toast.makeText(this, "Aucun vêtement dans ce closet", Toast.LENGTH_SHORT).show();
                    itemCountText.setText("0 items");
                    Log.e("LOAD_ITEMS", "Aucun item trouvé");
                }
            });
        });
    }
    // Méthode dans votre Activity
    private void setActiveTab(TextView activeTab) {
        TextView tabAll = findViewById(R.id.tab_all);
        TextView tabTops = findViewById(R.id.tab_tops);
        TextView tabPants = findViewById(R.id.tab_pants);

        tabAll.setTextColor(ContextCompat.getColor(this, R.color.tab_inactive));
        tabTops.setTextColor(ContextCompat.getColor(this, R.color.tab_inactive));
        tabPants.setTextColor(ContextCompat.getColor(this, R.color.tab_inactive));

        tabAll.setTypeface(null, Typeface.NORMAL);
        tabTops.setTypeface(null, Typeface.NORMAL);
        tabPants.setTypeface(null, Typeface.NORMAL);

        // Met en forme l'onglet actif
        activeTab.setTextColor(ContextCompat.getColor(this, R.color.tab_active));
        activeTab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        activeTab.setTypeface(null, Typeface.BOLD);
    }

    @Override
    public void onSelectionChanged() {
        // Implémentez si nécessaire
    }
}