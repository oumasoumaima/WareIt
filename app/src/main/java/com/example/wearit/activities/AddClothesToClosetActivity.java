package com.example.wearit.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wearit.R;
import com.example.wearit.activities.database.AppDatabase;
import com.example.wearit.adapters.SelectableClothingAdapter;
import com.example.wearit.dao.ClosetDao;
import com.example.wearit.models.ClosetClothingItem;
import com.example.wearit.models.ClothingItem;
import com.example.wearit.models.SelectableClothingItem;

import java.util.ArrayList;
import java.util.List;

public class AddClothesToClosetActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Button btnSave;
    private SelectableClothingAdapter adapter;
    private int closetId;
    private List<SelectableClothingItem> selectableItems;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_clothes_to_closet);

        recyclerView = findViewById(R.id.recyclerViewClothes);
        btnSave = findViewById(R.id.btnSaveSelection);

        closetId = getIntent().getIntExtra("closetId", -1);
        if (closetId == -1) {
            Toast.makeText(this, "Invalid closet", Toast.LENGTH_SHORT).show();
            finish();
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        new Thread(() -> {
            List<ClothingItem> allItems = AppDatabase.getInstance(this).clothingItemDao().getAllClothingItemsSync();
            List<SelectableClothingItem> selectableItems = new ArrayList<>();
            for (ClothingItem item : allItems) {
                selectableItems.add(new SelectableClothingItem(item));
            }

            runOnUiThread(() -> {
                adapter = new SelectableClothingAdapter(selectableItems);
                recyclerView.setAdapter(adapter);
            });
        }).start();

        // Handling the Save button click to add selected items to the closet
        btnSave.setOnClickListener(v -> {
            new Thread(() -> {
                ClosetDao closetDao = AppDatabase.getInstance(this).closetDao();
                for (SelectableClothingItem selected : adapter.getSelectedItems()) {
                    closetDao.insertClosetClothingItem(new ClosetClothingItem(closetId, selected.getItem().getId()));
                }

                // After adding to the database, fetch the updated list and notify the adapter
                runOnUiThread(() -> {
                    // Fetch updated items from the database
                    List<ClothingItem> updatedItems = AppDatabase.getInstance(this).clothingItemDao().getAllClothingItemsSync();
                    selectableItems.clear();
                    for (ClothingItem item : updatedItems) {
                        selectableItems.add(new SelectableClothingItem(item));
                    }

                    // Notify adapter that data has changed and refresh RecyclerView
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Clothes added!", Toast.LENGTH_SHORT).show();
                    finish(); // Close the activity
                });
            }).start();
        });
    }
}
