package com.example.wearit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.wearit.R;
import com.example.wearit.activities.database.AppDatabase;
import com.example.wearit.adapters.clothescalendaradapter;
import com.example.wearit.models.ClothingItem;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

public class ootd extends AppCompatActivity {
    private static final int REQUEST_CLOTHING_LIST = 1;

    private CalendarView calendarView;
    private Button btnViewClothingList;
    private ListView listViewClothingItems;
    private clothescalendaradapter clothesCalendarAdapter;
    private long selectedDate = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ootd);

        // Initialize views
        calendarView = findViewById(R.id.calendarView);
        btnViewClothingList = findViewById(R.id.buttonViewClothingList);
        listViewClothingItems = findViewById(R.id.listViewClothingItems);

        // Set up adapter with empty list
        clothesCalendarAdapter = new clothescalendaradapter(this, new ArrayList<>());
        listViewClothingItems.setAdapter(clothesCalendarAdapter);

        // Handle calendar date selection
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            selectedDate = new GregorianCalendar(year, month, dayOfMonth).getTimeInMillis();
            selectedDate = normalizeDate(selectedDate);
            Toast.makeText(ootd.this, "Date sélectionnée: " + selectedDate, Toast.LENGTH_SHORT).show();
            loadClothingItemsForDate(selectedDate);
        });

        // Open clothing selection screen
        btnViewClothingList.setOnClickListener(v -> {
            if (selectedDate != -1) {
                Intent intent = new Intent(ootd.this, ClothingListActivity.class);
                selectedDate = normalizeDate(selectedDate);
                intent.putExtra("selectedDate", selectedDate);
                startActivityForResult(intent, REQUEST_CLOTHING_LIST);
            } else {
                Toast.makeText(ootd.this, "Select a date first", Toast.LENGTH_SHORT).show();
            }
        });

        // Reload items if screen rotates or re-creates
        if (selectedDate != -1) {
            loadClothingItemsForDate(selectedDate);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CLOTHING_LIST && resultCode == RESULT_OK && selectedDate != -1) {
            selectedDate = normalizeDate(selectedDate);
            loadClothingItemsForDate(selectedDate);
            Toast.makeText(ootd.this, "Retour d'activité - Date sélectionnée: " + selectedDate, Toast.LENGTH_SHORT).show();
        }
    }

    private void loadClothingItemsForDate(long date) {
        AppDatabase.getInstance(this)
                .clothingItemWithDatesDao()
                .getClothingItemsForDate(date)
                .observe(this, items -> {
                    if (items != null && !items.isEmpty()) {
                        clothesCalendarAdapter.clear();
                        clothesCalendarAdapter.addAll(items);
                        Toast.makeText(ootd.this, "Articles récupérés: " + items.size(), Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(ootd.this, "Aucun article trouvé pour cette date", Toast.LENGTH_SHORT).show();
                        clothesCalendarAdapter.clear();
                    }
                    clothesCalendarAdapter.notifyDataSetChanged();
                });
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
