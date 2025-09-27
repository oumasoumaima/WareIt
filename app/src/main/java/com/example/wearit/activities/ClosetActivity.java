package com.example.wearit.activities;

import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wearit.R;
import com.example.wearit.adapters.ClothingAdapter;
import com.example.wearit.models.ClothingItem;

import java.util.ArrayList;
import java.util.List;
import com.example.wearit.activities.CreateClosetActivity;

public class ClosetActivity extends AppCompatActivity {

    private ClosetViewModel closetViewModel;
    private RecyclerView clothingRecyclerView;
    private ClothingAdapter clothingAdapter;
    private final List<ClothingItem> clothingItemList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_filtre);

        // Back button setup
        ImageButton backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> onBackPressed());

        // ViewModel setup (moved before using it)
        closetViewModel = new ViewModelProvider(this).get(ClosetViewModel.class);

        // RecyclerView setup
        clothingRecyclerView = findViewById(R.id.clothing_grid);
        clothingRecyclerView.setLayoutManager(new GridLayoutManager(this, 3));

        // Adapter setup
        clothingAdapter = new ClothingAdapter(clothingItemList, closetViewModel, new ClothingAdapter.OnItemInteractionListener() {
            @Override
            public void onItemClick(ClothingItem item, int position, View itemView) {
                Animation shake = AnimationUtils.loadAnimation(ClosetActivity.this, R.anim.shake);
                itemView.startAnimation(shake);
            }

            @Override
            public void onItemUpdate(ClothingItem item, int position) {
                Toast.makeText(ClosetActivity.this, "Updating item: " + item.getName(), Toast.LENGTH_SHORT).show();
            }
        });

        clothingRecyclerView.setAdapter(clothingAdapter);

        // Observe LiveData from ViewModel
        closetViewModel.getClothingItems().observe(this, clothingItems -> {
            clothingItemList.clear();
            if (clothingItems != null) {
                clothingItemList.addAll(clothingItems);
            }
            clothingAdapter.notifyDataSetChanged();
        });

        // Spinner setup
        Spinner sortingSpinner = findViewById(R.id.sorting_spinner);
        sortingSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                switch (position) {
                    case 0: closetViewModel.sortByRecentlyWorn(); break;
                    case 1: closetViewModel.sortByLeastWorn(); break;
                    case 2: closetViewModel.sortByMostWorn(); break;
                    case 3: closetViewModel.sortByCategory(); break;
                    case 4: closetViewModel.sortByRecentlyAdded(); break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {}
        });

        View rootView = findViewById(R.id.root_layout);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
