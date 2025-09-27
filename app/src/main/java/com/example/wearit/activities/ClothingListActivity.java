package com.example.wearit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.wearit.R;
import com.example.wearit.adapters.ClothingListAdapter;
import com.example.wearit.models.ClothingItem;
import com.example.wearit.models.ClothingItemDateCrossRef;
import com.example.wearit.activities.database.AppDatabase;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ClothingListActivity extends AppCompatActivity {
    private long selectedDate;
    private ListView listViewClothingItems;
    private ClothingListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clothing_list);

        // Retrieve selected date from intent
        selectedDate = getIntent().getLongExtra("selectedDate", -1);
        selectedDate = normalizeDate(selectedDate);
        // Initialize the ListView
        listViewClothingItems = findViewById(R.id.listViewClothing);
        loadClothingItems();
        listViewClothingItems.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        // Set up button for saving selections
        Button btnSaveSelections = findViewById(R.id.buttonSaveSelection);

        btnSaveSelections.setOnClickListener(v -> saveSelectedItemsAndFinish());
    }

    private void loadClothingItems() {
        AppDatabase.getInstance(this)
                .clothingItemDao()
                .getAllClothingItems()
                .observe(this, items -> {
                    // Pass the ListView as the third argument
                   adapter = new ClothingListAdapter(ClothingListActivity.this, items, listViewClothingItems);
                  //  ArrayAdapter<ClothingItem> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, items);
                    listViewClothingItems.setAdapter(adapter);

                    listViewClothingItems.setAdapter(adapter);
                });
    }

    private void saveSelectedItemsAndFinish() {
        new Thread(() -> {
            List<Long> selectedItemIds = new ArrayList<>();
            List<ClothingItemDateCrossRef> crossRefs = new ArrayList<>();
            long normalizedDate = normalizeDate(selectedDate);
            for (int i = 0; i < listViewClothingItems.getCount(); i++) {
                if (listViewClothingItems.isItemChecked(i)) {
                    ClothingItem item = adapter.getItem(i);
                    selectedItemIds.add((long) item.getId());
                    crossRefs.add(new ClothingItemDateCrossRef(item.getId(), selectedDate));
                }
            }

            if (!crossRefs.isEmpty()) {
                AppDatabase.getInstance(this).clothingItemWithDatesDao().insertCrossRefs(crossRefs);
            }

            // Create the result Intent
            Intent resultIntent = new Intent();
            resultIntent.putExtra("selectedClothingIds", selectedItemIds.toArray(new Long[0]));
            setResult(RESULT_OK, resultIntent);

            runOnUiThread(() -> {
                Toast.makeText(getApplicationContext(), "Saved " + selectedItemIds.size() + " selections.", Toast.LENGTH_SHORT).show();
                finish(); // Close the activity and return the result
            });
        }).start();
    }
    private long normalizeDate(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

}
