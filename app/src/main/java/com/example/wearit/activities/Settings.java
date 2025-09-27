package com.example.wearit.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;

import com.example.wearit.R;
import com.example.wearit.activities.database.AppDatabase;
import com.example.wearit.dao.ClothingItemDao;
import com.example.wearit.models.ClothingItem;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.List;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class Settings extends AppCompatActivity {

    private static final String PREFS_NAME = "AppPrefs";
    private static final String WEEK_START_KEY = "week_start";
    private static final String TEMP_UNIT_KEY = "temp_unit";
    private SharedPreferences sharedPreferences;

    private AppDatabase appDatabase;
    private TextView itemCountText;
    private ProgressBar progressBar;

    private TextView deleteAccountTextView;
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        TextView serviceTermsText = findViewById(R.id.serviceTermsText);

        serviceTermsText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Créer un Intent pour lancer l'Activity des termes
                Intent intent = new Intent(Settings.this, serviceterms.class);
                startActivity(intent);
            }
        });

        deleteAccountTextView = findViewById(R.id.deleteAccountTextView);

        deleteAccountTextView.setOnClickListener(v -> showPasswordDialog());

        TextView signOutTextView = findViewById(R.id.sign_out_text); // <-- adapte à l’ID réel si différent
        signOutTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut(); // Déconnexion Firebase

                // Redirection vers l'écran de connexion
                Intent intent = new Intent(Settings.this, LoginActivity.class); // <-- remplace LoginActivity par ta classe d'accueil
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Efface le backstack
                startActivity(intent);
                finish();
            }
        });

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        appDatabase = AppDatabase.getInstance(this);

        TextView faqText = findViewById(R.id.faqText);
        faqText.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.this, FAQ.class);
            startActivity(intent);
        });
        // Find views
        ImageButton backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> onBackPressed());

        // Existing views for settings
        TextView profileSettings = findViewById(R.id.profile_settings);
        TextView personalInfo = findViewById(R.id.PersonalInfo);
        TextView quickClosetReview = findViewById(R.id.Quickclosetrev);

        // New preference fields from your XML
        TextView weekStartField = findViewById(R.id.week_start_day);
        TextView temperatureUnitField = findViewById(R.id.temperature_unit);

        // Load saved preferences with defaults
        weekStartField.setText(sharedPreferences.getString(WEEK_START_KEY, "Sunday"));
        temperatureUnitField.setText(sharedPreferences.getString(TEMP_UNIT_KEY, "°C"));

        // Item count views
        progressBar = findViewById(R.id.progressBar);
        itemCountText = findViewById(R.id.itemCountText);

        // Fetch and update the item count from the database
        updateItemCount();

        // Set click listeners
        profileSettings.setOnClickListener(v -> startActivity(new Intent(Settings.this, Profilesettings.class)));
        personalInfo.setOnClickListener(v -> startActivity(new Intent(Settings.this, Personalinfo.class)));
        quickClosetReview.setOnClickListener(v -> startActivity(new Intent(Settings.this, Quickclosetreview.class)));

        // Add click listeners for the new preference fields
        weekStartField.setOnClickListener(v -> showWeekStartBottomSheet(weekStartField));
        temperatureUnitField.setOnClickListener(v -> showTemperatureUnitBottomSheet(temperatureUnitField));
    }

    private void updateItemCount() {
        // Fetch the LiveData object for clothing items
        ClothingItemDao dao = appDatabase.clothingItemDao();
        LiveData<List<ClothingItem>> clothingItemsLiveData = (LiveData<List<ClothingItem>>) dao.getAllClothingItems();

        // Observe the LiveData for changes
        clothingItemsLiveData.observe(this, clothingItems -> {
            if (clothingItems != null) {
                int totalItems = clothingItems.size();  // Count items in DB
                int maxItems = 100;  // Set maximum items for the progress bar (can be dynamic if needed)

                // Update UI on the main thread
                progressBar.setProgress(totalItems);
                itemCountText.setText(totalItems + "/" + maxItems);
            }
        });
    }
    private void showWeekStartBottomSheet(TextView weekStartField) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View bottomSheetView = LayoutInflater.from(this).inflate(
                R.layout.bottom_sheet_week_start,
                null
        );
        bottomSheetDialog.setContentView(bottomSheetView);

        RadioGroup radioGroup = bottomSheetView.findViewById(R.id.weekStartRadioGroup);
        Button changeButton = bottomSheetView.findViewById(R.id.changeButton);

        // Set current selection based on what's shown in the TextView
        if (weekStartField.getText().toString().equals("Sunday")) {
            radioGroup.check(R.id.radioSunday);
        } else {
            radioGroup.check(R.id.radioMonday);
        }

        changeButton.setOnClickListener(v -> {
            int selectedId = radioGroup.getCheckedRadioButtonId();
            String selectedDay = (selectedId == R.id.radioSunday) ? "Sunday" : "Monday";

            // Save preference and update UI
            sharedPreferences.edit().putString(WEEK_START_KEY, selectedDay).apply();
            weekStartField.setText(selectedDay);
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.show();
    }

    private void showTemperatureUnitBottomSheet(TextView temperatureUnitField) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View bottomSheetView = LayoutInflater.from(this).inflate(
                R.layout.bottom_sheet_temperature_unit,
                null
        );
        bottomSheetDialog.setContentView(bottomSheetView);

        RadioGroup radioGroup = bottomSheetView.findViewById(R.id.tempUnitRadioGroup);
        Button changeButton = bottomSheetView.findViewById(R.id.changeTempButton);

        // Set current selection based on what's shown in the TextView
        if (temperatureUnitField.getText().toString().equals("°F")) {
            radioGroup.check(R.id.radioFahrenheit);
        } else {
            radioGroup.check(R.id.radioCelsius);
        }

        changeButton.setOnClickListener(v -> {
            int selectedId = radioGroup.getCheckedRadioButtonId();
            String selectedUnit = (selectedId == R.id.radioFahrenheit) ? "°F" : "°C";

            // Save preference and update UI
            sharedPreferences.edit().putString(TEMP_UNIT_KEY, selectedUnit).apply();
            temperatureUnitField.setText(selectedUnit);
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.show();
    }

    private void showPasswordDialog() {
        if (currentUser == null || currentUser.getEmail() == null) {
            Toast.makeText(this, "No user signed in", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirm Password");

        // Champ mot de passe
        final EditText passwordInput = new EditText(this);
        passwordInput.setHint("Enter your password");
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        builder.setView(passwordInput);

        builder.setPositiveButton("Confirm", (dialog, which) -> {
            String password = passwordInput.getText().toString();
            if (password.isEmpty()) {
                Toast.makeText(this, "Password cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            deleteUserDataAndAccount(password);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void reAuthenticateAndDelete(String password) {
        String email = currentUser.getEmail();
        AuthCredential credential = EmailAuthProvider.getCredential(email, password);

        currentUser.reauthenticate(credential).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Authentifié : on peut supprimer
                currentUser.delete().addOnCompleteListener(deleteTask -> {
                    if (deleteTask.isSuccessful()) {
                        Toast.makeText(this, "Account deleted", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    } else {
                        Toast.makeText(this, "Failed to delete account: " + deleteTask.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                Toast.makeText(this, "Authentication failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }


    private void deleteUserDataAndAccount(String password) {
        String uid = currentUser.getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Supprimer les données de l'utilisateur
        db.collection("users").document(uid).delete().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Ensuite, supprimer le compte
                reAuthenticateAndDelete(password);
            } else {
                Toast.makeText(this, "Failed to delete user data", Toast.LENGTH_SHORT).show();
            }
        });



    }

}
