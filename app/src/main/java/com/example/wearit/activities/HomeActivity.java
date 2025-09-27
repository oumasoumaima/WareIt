package com.example.wearit.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.wearit.R;
import com.example.wearit.adapters.ClosetAdapter;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import com.google.android.material.tabs.TabLayout;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;


import com.squareup.picasso.Picasso;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;
import com.example.wearit.activities.database.AppDatabase;
import com.example.wearit.models.Closet;

import java.util.concurrent.Executors;
public class HomeActivity extends AppCompatActivity {
    private ImageView profileImageView;
    private static final String TAG = "HomeActivity";
    private static final int REQUEST_LOCATION_PERMISSION = 100;
    private static final String WEATHER_API_KEY = "619b2e78e1a6948ef741078669840019";

    private TextView usernameTextView, emailTextView, fullDateTextView;
    private FusedLocationProviderClient fusedLocationClient;
    private ImageView plusButton;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private FirebaseStorage storage;
    private StorageReference storageReference;

    private AppDatabase localDb;
    private LinearLayout closetContainer;

    private RecyclerView closetRecyclerView;
    private ClosetAdapter closetAdapter;
    private TextView itemsCountText;
    private TextView itemCountText;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate started");
// Set content view first before finding views
        setContentView(R.layout.test_home);
        Log.d(TAG, "Layout inflated successfully");
        itemCountText = findViewById(R.id.item_count_text);
        itemsCountText = findViewById(R.id.itemsCount);
        // Initialize RecyclerView
        closetRecyclerView = findViewById(R.id.closet_container);
        closetRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        closetAdapter = new ClosetAdapter(new ArrayList<Closet>(), this);
        closetRecyclerView.setAdapter(closetAdapter);
        RecyclerView recyclerView = findViewById(R.id.closet_container);  // ✅ CORRECT
        // ID of container in layout
        localDb = AppDatabase.getInstance(getApplicationContext());
        updateClothingItemCount();
        updateClosetCount();
        loadClosetsFromLocalDb();



        plusButton = findViewById(R.id.plusButton);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        fetchUserData();

        // Initialisez FirebaseStorage et la référence
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();
        // Exemple d'URL ou de chemin d'image dans Firebase Storage
        String imagePath = "users/profile_images/your_image.jpg";  // Remplacez par votre propre chemin

        // Chargez l'image dans l'ImageView avec Picasso ou Glide
        loadProfileImage(imagePath);

        LinearLayout btnCreateCloset = findViewById(R.id.btn_create_closet);
        btnCreateCloset.setOnClickListener(v -> {
            Toast.makeText(this, "Going to CreateClosetActivity", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, CreateClosetActivity.class));
        });

        TabLayout tabLayout = findViewById(R.id.tab_layout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 1) {  // OOTD is at position 1 (0-based)
                    Intent intent = new Intent(HomeActivity.this, ootd.class);
                    startActivity(intent);
                    tabLayout.selectTab(tabLayout.getTabAt(0)); // Return to first tab
                }
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
        // Set OnClickListener to navigate to AddClothingActivity
        plusButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to go to AddClothingActivity
                Intent intent = new Intent(HomeActivity.this,addclothes.class);
                startActivity(intent);
            }
        });


        try {
            initViews();
            //handleIntentData();
            setupClickListeners();
            checkLocationPermission();
            fetchUserData();

            displayDaysOfWeek();
            displayFullDate();

        } catch (Exception e) {
            Log.e(TAG, "Initialization failed", e);
            Toast.makeText(this, "App initialization error", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadClosetsFromLocalDb();
        updateClothingItemCount();
        updateClosetCount();
    }
    private void initViews() {
        Log.d(TAG, "Initializing views");
        try {
            usernameTextView = findViewById(R.id.text_username);
            emailTextView = findViewById(R.id.text_email);
            fullDateTextView = findViewById(R.id.text_full_date);

            if (usernameTextView == null || emailTextView == null || fullDateTextView == null) {
                Log.e(TAG, "Critical views not found");
                throw new RuntimeException("Required views missing in layout");
            }

            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
            Log.d(TAG, "Views initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "View initialization failed", e);
            throw e;
        }
    }
    private void loadProfileImage(String imagePath) {
        // Obtenez la référence de l'image dans Firebase Storage
        StorageReference imageRef = storageReference.child(imagePath);

        // Utilisez Picasso ou Glide pour charger l'image
        imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
            // Charge l'image dans l'ImageView
            Picasso.get().load(uri).into(profileImageView); // Picasso est plus simple pour charger les images
        }).addOnFailureListener(exception -> {
            Log.e(TAG, "Erreur de récupération de l'image : " + exception.getMessage());
            Toast.makeText(HomeActivity.this, "Erreur de récupération de l'image", Toast.LENGTH_SHORT).show();
        });
    }
    private void fetchUserData() {
        Log.d(TAG, "Fetching user data from Firestore");
        String userId = mAuth.getCurrentUser().getUid();
        DocumentReference userRef = db.collection("users").document(userId);

        userRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String username = documentSnapshot.getString("nickname");
                String email = documentSnapshot.getString("email");

                if (username != null && email != null) {
                    usernameTextView.setText(username);
                    emailTextView.setText(email);
                } else {
                    Log.e(TAG, "Username or email not found in Firestore");
                    Toast.makeText(HomeActivity.this, "User data missing", Toast.LENGTH_SHORT).show();
                }
            } else {
                Log.e(TAG, "User document does not exist");
                Toast.makeText(HomeActivity.this, "User not found", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Error fetching user data", e);
            Toast.makeText(HomeActivity.this, "Error fetching data", Toast.LENGTH_SHORT).show();
        });
    }
    private void handleIntentData() {
        Log.d(TAG, "Handling intent data");
        try {
            Intent intent = getIntent();
            if (intent != null) {
                String username = intent.getStringExtra("username");
                String email = intent.getStringExtra("email");
                String birthdate = intent.getStringExtra("birthdate");

                Log.d(TAG, "Received data - Username: " + username +
                        ", Email: " + email + ", Birthdate: " + birthdate);

                if (username == null || email == null) {
                    Log.e(TAG, "Missing required user data");
                    Toast.makeText(this, "User data missing", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                usernameTextView.setText(username);
                emailTextView.setText(email);
            } else {
                Log.e(TAG, "No intent received");
                Toast.makeText(this, "App error occurred", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error handling intent data", e);
            Toast.makeText(this, "Data processing error", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        Log.d(TAG, "Setting up click listeners");
        try {
            // Settings button (ImageView)
            ImageView settingsButton = findViewById(R.id.mypage_button);
            if (settingsButton != null) {
                settingsButton.setOnClickListener(v -> {
                    Log.d(TAG, "Settings button clicked");
                    startActivity(new Intent(HomeActivity.this, Settings.class));
                });
            } else {
                Log.w(TAG, "Settings button not found");
            }

            // All clothes container (RelativeLayout)
            RelativeLayout allClothesContainer = findViewById(R.id.all_clothes_container);
            if (allClothesContainer != null) {
                allClothesContainer.setOnClickListener(v -> {
                    Log.d(TAG, "All clothes container clicked");
                    startActivity(new Intent(HomeActivity.this, ClosetActivity.class));
                });
            } else {
                Log.w(TAG, "All clothes container not found");
            }

            // All clothes image (ImageView)
            ImageView allClothesImage = findViewById(R.id.image_all_clothes);
            if (allClothesImage != null) {
                allClothesImage.setOnClickListener(v -> {
                    Log.d(TAG, "All clothes image clicked");
                    startActivity(new Intent(HomeActivity.this, ClosetActivity.class));
                });
            } else {
                Log.w(TAG, "All clothes image not found");
            }

            // My page button (LinearLayout - if exists)
            androidx.appcompat.widget.AppCompatImageView myPageLayout = findViewById(R.id.mypage_button);
            if (myPageLayout != null) {
                myPageLayout.setOnClickListener(v -> {
                    Log.d(TAG, "My page layout clicked");
                    startActivity(new Intent(HomeActivity.this, Settings.class));
                });
            }

        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
        }
    }

    // ... [Rest of your existing methods remain unchanged]
    // All other methods (checkLocationPermission, getLastLocation, etc.) stay the same
    // Just make sure they're included in your final code

    private void checkLocationPermission() {
        Log.d(TAG, "Checking location permission");
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "Location permission already granted");
            getLastLocation();
        } else {
            Log.d(TAG, "Requesting location permission");
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_PERMISSION
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Log.d(TAG, "onRequestPermissionsResult: " + requestCode);

        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Location permission granted");
                getLastLocation();
            } else {
                Log.w(TAG, "Location permission denied");
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void getLastLocation() {
        Log.d(TAG, "Attempting to get last location");
        try {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                Log.w(TAG, "Location permission not granted");
                return;
            }

            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            double latitude = location.getLatitude();
                            double longitude = location.getLongitude();
                            Log.d(TAG, "Location obtained - Lat: " + latitude + ", Lon: " + longitude);
                            fetchWeatherData(latitude, longitude);
                            updateLocationName(latitude, longitude);
                        } else {
                            Log.w(TAG, "Location is null");
                            Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Location request failed", e);
                        Toast.makeText(this, "Location error", Toast.LENGTH_SHORT).show();
                    });
        } catch (Exception e) {
            Log.e(TAG, "Error getting location", e);
        }
    }

    private void updateLocationName(double latitude, double longitude) {
        Log.d(TAG, "Updating location name");
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                String city = addresses.get(0).getLocality();
                Log.d(TAG, "Detected city: " + city);
                // You can update UI with city name here
            }
        } catch (IOException e) {
            Log.e(TAG, "Geocoder error", e);
        }
    }

    private void displayDaysOfWeek() {
        Log.d(TAG, "Displaying days of week");
        try {
            LinearLayout daysContainer = findViewById(R.id.layout_days_container);
            daysContainer.removeAllViews();

            String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
            int todayIndex = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1;

            for (int i = 0; i < days.length; i++) {
                TextView dayTextView = new TextView(this);
                dayTextView.setText(days[i]);
                dayTextView.setTextSize(14);
                dayTextView.setTextColor(getResources().getColor(R.color.black));
                dayTextView.setPadding(16, 8, 16, 8);

                if (i == todayIndex) {
                    dayTextView.setBackgroundResource(R.drawable.rounded_boutton);
                    dayTextView.setTextColor(getResources().getColor(android.R.color.white));
                }

                daysContainer.addView(dayTextView);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error displaying days of week", e);
        }
    }

    private void displayFullDate() {
        Log.d(TAG, "Displaying full date");
        try {
            String dateString = new SimpleDateFormat("EEE MMM d", Locale.getDefault())
                    .format(new Date());
            fullDateTextView.setText(dateString + " Today | météo");
        } catch (Exception e) {
            Log.e(TAG, "Error displaying date", e);
        }
    }

    private void fetchWeatherData(double latitude, double longitude) {
        Log.d(TAG, "Fetching weather data");
        String url = "https://api.openweathermap.org/data/2.5/weather?lat=" + latitude +
                "&lon=" + longitude + "&appid=" + WEATHER_API_KEY + "&units=metric";

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e(TAG, "Weather API request failed", e);
                runOnUiThread(() -> Toast.makeText(HomeActivity.this,
                        "Weather update failed", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                try {
                    if (!response.isSuccessful()) {
                        Log.e(TAG, "Weather API error: " + response.code());
                        return;
                    }

                    String responseData = response.body().string();
                    JSONObject jsonObject = new JSONObject(responseData);
                    JSONObject main = jsonObject.getJSONObject("main");
                    double temperature = main.getDouble("temp");
                    String currentDate = new SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
                            .format(new Date());

                    Log.d(TAG, "Weather data received - Temp: " + temperature);

                    runOnUiThread(() -> {
                        if (!isFinishing() && !isDestroyed()) {
                            fullDateTextView.setText(currentDate + " - " +
                                    temperature + "°C \uD83C\uDF24\uFE0F");
                        }
                    });
                } catch (JSONException e) {
                    Log.e(TAG, "Weather JSON parsing error", e);
                } catch (Exception e) {
                    Log.e(TAG, "Weather data processing error", e);
                }
            }
        });
    }


   /* private void loadClosetsFromLocalDb() {
        Toast.makeText(this, "Starting to load closets...", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "loadClosetsFromLocalDb() called");

        Executors.newSingleThreadExecutor().execute(() -> {
            Log.d(TAG, "Background thread started");
            try {
                List<Closet> closets = localDb.closetDao().getAllClosets();
                Log.d(TAG, "Fetched " + closets.size() + " closets from database");

                // Debug: Print closet names if any exist
                if (!closets.isEmpty()) {
                    for (Closet closet : closets) {
                        Log.d(TAG, "Found closet: " + closet.getName() + " (ID: " + closet.getId() + ")");
                    }
                }

                runOnUiThread(() -> {
                    Toast.makeText(HomeActivity.this,
                            "Found " + closets.size() + " closets in DB",
                            Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "UI thread - processing " + closets.size() + " closets");

                    try {
                        closetContainer.removeAllViews();
                        Log.d(TAG, "Cleared closet container");

                        if (closets.isEmpty()) {
                            Toast.makeText(HomeActivity.this,
                                    "No closets found in database",
                                    Toast.LENGTH_SHORT).show();
                            Log.d(TAG, "No closets to display");

                            TextView noClosetsText = new TextView(this);
                            noClosetsText.setText("No closets yet. Create one!");
                            noClosetsText.setTextSize(16);
                            noClosetsText.setTextColor(Color.GRAY);
                            noClosetsText.setGravity(Gravity.CENTER);
                            noClosetsText.setPadding(0, 32, 0, 0);
                            closetContainer.addView(noClosetsText);
                            return;
                        }

                        // Simple debug display - just show text views for each closet
                        for (Closet closet : closets) {
                            Log.d(TAG, "Adding closet to UI: " + closet.getName());

                            TextView closetView = new TextView(this);
                            closetView.setText(closet.getName());
                            closetView.setTextSize(20);
                            closetView.setTextColor(Color.BLACK);
                            closetView.setPadding(16, 16, 16, 16);
                            closetView.setBackgroundColor(Color.LTGRAY);
                            closetView.setLayoutParams(new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            ));

                            closetContainer.addView(closetView);
                        }

                        Toast.makeText(HomeActivity.this,
                                closets.size() + " closets displayed",
                                Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Log.e(TAG, "UI Thread Error: " + e.getMessage(), e);
                        Toast.makeText(HomeActivity.this,
                                "Error displaying closets: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Database Error: " + e.getMessage(), e);
                runOnUiThread(() -> {
                    Toast.makeText(HomeActivity.this,
                            "Database error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    } */
   private void loadClosetsFromLocalDb() {
       Toast.makeText(this, "Loading closets...", Toast.LENGTH_SHORT).show();

       Executors.newSingleThreadExecutor().execute(() -> {
           try {
               List<Closet> closets = localDb.closetDao().getAllClosets();

               runOnUiThread(() -> {
                   if (closets.isEmpty()) {
                       Toast.makeText(this, "No closets found", Toast.LENGTH_SHORT).show();
                       TextView noClosetsText = new TextView(this);
                       noClosetsText.setText("No closets yet. Create one!");
                       noClosetsText.setTextSize(16);
                       noClosetsText.setTextColor(Color.GRAY);
                       noClosetsText.setGravity(Gravity.CENTER);
                       noClosetsText.setPadding(0, 32, 0, 0);
                       closetContainer.addView(noClosetsText);

                   } else {
                       Toast.makeText(this,
                               "Loaded " + closets.size() + " closets",
                               Toast.LENGTH_SHORT).show();
                   }

                   // Update adapter with new data
                   closetAdapter.updateClosets(closets);
               });

           } catch (Exception e) {
               runOnUiThread(() -> {
                   Toast.makeText(this,
                           "Error loading closets: " + e.getMessage(),
                           Toast.LENGTH_LONG).show();
                   Log.e(TAG, "Database error", e);
               });
           }
       });
   }
    private void updateClothingItemCount() {
        Executors.newSingleThreadExecutor().execute(() -> {
            int count = localDb.clothingItemDao().getClothingItemCount();
            runOnUiThread(() -> {
                TextView itemCountText = findViewById(R.id.item_count_text);
                TextView itemsCountText = findViewById(R.id.itemsCount);
                String itemText = count == 1 ? "1 Item" : count + " Items";
                itemCountText.setText(itemText);
                itemsCountText.setText(String.valueOf(count));
            });
        });
    }
    private void updateClosetCount() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                int count = localDb.closetDao().getClosetCount();
                runOnUiThread(() -> {
                    TextView closetCountText = findViewById(R.id.closetCountText); // Assure-toi que cet ID est bien dans ton XML
                    if (closetCountText != null) {
                        closetCountText.setText(String.valueOf(count)); // Affiche uniquement le nombre
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Error updating closet count", e);
            }
        });
    }

}