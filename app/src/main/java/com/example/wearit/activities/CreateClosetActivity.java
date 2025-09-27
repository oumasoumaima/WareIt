package com.example.wearit.activities;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.Manifest;
import com.example.wearit.R;
import com.example.wearit.activities.database.AppDatabase;
import com.example.wearit.adapters.BottomSheetClothingAdapter;
import com.example.wearit.adapters.ClothingItemAdapter;
import com.example.wearit.dao.ClosetDao;
import com.example.wearit.dao.ClothingItemDao;
import com.example.wearit.models.ClosetClothingItem;
import com.example.wearit.models.ClothingItem;
import com.example.wearit.models.Closet;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class CreateClosetActivity extends AppCompatActivity {

    private ActivityResultLauncher<Intent> pickImageLauncher;
    private ActivityResultLauncher<String> requestPermissionLauncherGallery;

    private EditText closetNameEditText;
    private Button doneButton;
    private ImageButton backButton;
    private ImageView coverImageView;

    private boolean isImageSelected = false;
    private Bitmap imageBitmap;

    private ClosetViewModel viewModel;

    private AppDatabase appDatabase;
    private ClosetDao closetDao;
    private ClothingItemDao clothingItemDao;

    private List<ClothingItem> selectedItems = new ArrayList<>();
    private List<ClothingItem> allItems = new ArrayList<>();
    private List<ClothingItem> filteredItems = new ArrayList<>();
    private BottomSheetClothingAdapter bottomSheetAdapter;
    private View bottomSheetView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_closet);

        appDatabase = AppDatabase.getInstance(getApplicationContext());
        closetDao = appDatabase.closetDao();
        clothingItemDao = appDatabase.clothingItemDao();

        closetNameEditText = findViewById(R.id.closetNameEditText);
        doneButton = findViewById(R.id.doneButton);
        backButton = findViewById(R.id.backButton);
        coverImageView = findViewById(R.id.coverImageView);
        viewModel = new ViewModelProvider(this).get(ClosetViewModel.class);

        // Désactiver le bouton Done au démarrage
        doneButton.setEnabled(false);
        doneButton.setBackgroundColor(getResources().getColor(R.color.Green));

        // Action retour
        backButton.setOnClickListener(v -> onBackPressed());



        // Gérer la saisie du nom
        closetNameEditText.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                checkButtonState();
            }

            @Override
            public void afterTextChanged(android.text.Editable editable) {}
        });

        // Initialiser la permission
        requestPermissionLauncherGallery =
                registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                    if (isGranted) {
                        openGallery();
                    } else {
                        Toast.makeText(CreateClosetActivity.this, "Permission Denied", Toast.LENGTH_SHORT).show();
                    }
                });

        // Initialiser le launcher de sélection d'image
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        try {
                            Bitmap selectedImageBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImageUri);
                            coverImageView.setImageBitmap(selectedImageBitmap);
                            coverImageView.setVisibility(View.VISIBLE);
                            imageBitmap = selectedImageBitmap;
                            isImageSelected = true;
                            checkButtonState();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                });

        // Lancer la galerie si le bouton + est cliqué
        findViewById(R.id.plusButton).setOnClickListener(v -> {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissionLauncherGallery.launch(Manifest.permission.READ_MEDIA_IMAGES);
                } else {
                    openGallery();
                }
            } else {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissionLauncherGallery.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
                } else {
                    openGallery();
                }
            }
        });

        // When "Done" button is clicked, store the closet and show the bottom sheet
        // When Done button is clicked - JUST creates the closet
        doneButton.setOnClickListener(v -> {
            String closetName = closetNameEditText.getText().toString().trim();
            if (closetName.isEmpty()) {
                Toast.makeText(this, "Please enter a closet name", Toast.LENGTH_SHORT).show();
                return;
            }

            // Convert image to byte array
            byte[] byteArray = null;
            if (imageBitmap != null) {
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                imageBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                byteArray = stream.toByteArray();
            }

            // Create and insert closet

            String imageUri = null;
            if (imageBitmap != null) {
                imageUri = saveImageToFile(imageBitmap); // Save to file and get URI
            }
            Closet newCloset = new Closet(closetName, imageUri);

            Executors.newSingleThreadExecutor().execute(() -> {
                long idLong = closetDao.insert(newCloset);
                int closetId = (int) idLong; // Store closet and get ID

                runOnUiThread(() -> Toast.makeText(this, "Closet ID: " + closetId, Toast.LENGTH_SHORT).show());

                if (closetId == -1) {
                    runOnUiThread(() -> Toast.makeText(this, "Error inserting closet", Toast.LENGTH_SHORT).show());
                    return;
                } else {
                    runOnUiThread(() -> showBottomSheet(closetId));
                }


                runOnUiThread(() -> {
                    showBottomSheet(closetId); // Pass the closet ID to the bottom sheet
                });
            });
        });

    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        pickImageLauncher.launch(intent);
    }

    private void checkButtonState() {
        String closetName = closetNameEditText.getText().toString().trim();
        if (!closetName.isEmpty() && isImageSelected) {
            doneButton.setEnabled(true);
            doneButton.setBackgroundColor(getResources().getColor(R.color.colorPrimaryDark));
        } else {
            doneButton.setEnabled(false);
            doneButton.setBackgroundColor(getResources().getColor(R.color.Green));
        }
    }

    // Inside the showBottomSheet() method
    private void showBottomSheet(int closetId) {
        Toast.makeText(this, "BottomSheet creation started", Toast.LENGTH_SHORT).show();

        bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_layout, null);
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        bottomSheetDialog.setContentView(bottomSheetView);

        RecyclerView recyclerView = bottomSheetView.findViewById(R.id.recyclerView);
        Button buttonAddItems = bottomSheetView.findViewById(R.id.button_add_items);
        Spinner spinnerFilter = bottomSheetView.findViewById(R.id.spinner_filter);

        // Initialisation de l'adapter
        bottomSheetAdapter = new BottomSheetClothingAdapter(
                this,
                filteredItems,
                () -> {
                    int count = 0;
                    for (ClothingItem item : filteredItems) {
                        if (item.isSelected()) count++;
                    }
                    buttonAddItems.setText(count > 0 ? "Add (" + count + " items)" : "Add Items");
                }
        );

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(bottomSheetAdapter);

        // Toast 4: RecyclerView setup complete
        Toast.makeText(this, "RecyclerView setup complete", Toast.LENGTH_SHORT).show();

        // Load data from database
        Executor executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                List<ClothingItem> items = clothingItemDao.getAllClothingItemsSync();

                runOnUiThread(() -> {
                    // Toast 5: Data loaded from DB
                    Toast.makeText(CreateClosetActivity.this,
                            "Loaded " + items.size() + " items from DB",
                            Toast.LENGTH_LONG).show();

                    if (items.isEmpty()) {
                        // Toast 6: Empty database warning
                        Toast.makeText(CreateClosetActivity.this,
                                "WARNING: Database is empty!",
                                Toast.LENGTH_LONG).show();
                    }

                    allItems.clear();
                    allItems.addAll(items);
                    filteredItems.clear();
                    filteredItems.addAll(items);

                    bottomSheetAdapter.notifyDataSetChanged();

                    // Toast 7: Adapter updated
                    Toast.makeText(CreateClosetActivity.this,
                            "Adapter updated with " + filteredItems.size() + " items",
                            Toast.LENGTH_LONG).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    // Toast 8: Database error
                    Toast.makeText(CreateClosetActivity.this,
                            "ERROR: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    Log.e("BottomSheet", "Database error", e);
                });
            }
        });
        // Dans showBottomSheet(), modifiez le click listener du bouton :
        buttonAddItems.setOnClickListener(v -> {
            List<ClothingItem> selectedItems = new ArrayList<>();
            for (ClothingItem item : filteredItems) {
                if (item.isSelected()) {
                    selectedItems.add(item);
                }
            }

            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "Sélectionnez au moins un item", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(CreateClosetActivity.this, ClosetDetailsActivity.class);
            intent.putExtra("closet_id", closetId);

            // Important: Créez une nouvelle liste avec les IDs pour éviter les problèmes Parcelable
            ArrayList<Integer> selectedItemIds = new ArrayList<>();
            for (ClothingItem item : selectedItems) {
                selectedItemIds.add(item.getId());
            }
            intent.putIntegerArrayListExtra("selected_item_ids", selectedItemIds);

            if (bottomSheetDialog != null && bottomSheetDialog.isShowing()) {
                bottomSheetDialog.dismiss();
            }

            startActivity(intent);
        });

        // Set up filters (keep your existing filter code)
        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                String selectedCategory = parent.getItemAtPosition(pos).toString();
                // ... your filter code ...

                // Toast 9: Filter applied
                Toast.makeText(CreateClosetActivity.this,
                        "Filter: " + selectedCategory,
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Show BottomSheet
        bottomSheetDialog.show();

        // Toast 10: BottomSheet displayed
        Toast.makeText(this, "BottomSheet displayed", Toast.LENGTH_SHORT).show();
    }

    private String saveImageToFile(Bitmap bitmap) {
        try {
            // Create image file in app's private storage
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String imageFileName = "CLOSET_" + timeStamp + ".jpg";
            File imageFile = new File(storageDir, imageFileName);

            // Compress and save the bitmap
            try (FileOutputStream out = new FileOutputStream(imageFile)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
                return imageFile.getAbsolutePath(); // Return the file path
            }
        } catch (IOException e) {
            Log.e("ImageSave", "Error saving image", e);
            return null;
        }
    }
}
