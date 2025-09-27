package com.example.wearit.activities;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wearit.R;
import com.example.wearit.adapters.ItemAdapter;
import com.example.wearit.activities.database.AppDatabase;
import com.example.wearit.models.ClothingItem;

public class ItemListActivity extends AppCompatActivity {

    private RecyclerView recyclerViewItems;
    private ItemAdapter adapter;
    private TextView titleText;
    private ImageButton backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_list);

        // Initialize views
        titleText = findViewById(R.id.titleText);
        recyclerViewItems = findViewById(R.id.recyclerViewItems);
        backButton = findViewById(R.id.backButton);

        titleText.setText("All Clothing Items");
        backButton.setOnClickListener(v -> finish());

        // Setup RecyclerView
        recyclerViewItems.setLayoutManager(new GridLayoutManager(this, 3));

        // Observe LiveData from Room
        AppDatabase db = AppDatabase.getInstance(this);
        db.clothingItemDao().getAllClothingItems().observe(this, items -> {
            adapter = new ItemAdapter(this, items, () -> {});
            recyclerViewItems.setAdapter(adapter);
        });
    }
}
