package com.example.wearit.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.wearit.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.lang.reflect.Field;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class SignUp3Activity extends AppCompatActivity {

    private NumberPicker monthPicker, dayPicker, yearPicker;
    private TextView selectedDateText;
    private MaterialButton completeButton;
    private TextView backButton;

    private String email, password;
    private String nickname;

    private FirebaseAuth mAuth;  // ✅ Firebase Auth
    private FirebaseFirestore db; // ✅ Firestore

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.test_signup3);

        mAuth = FirebaseAuth.getInstance();  // ✅ Initialiser Firebase
        db = FirebaseFirestore.getInstance(); // ✅ Initialiser Firestore

        // Initialize views
        monthPicker = findViewById(R.id.monthPicker);
        dayPicker = findViewById(R.id.dayPicker);
        yearPicker = findViewById(R.id.yearPicker);
        selectedDateText = findViewById(R.id.selectedDateText);
        completeButton = findViewById(R.id.completeButton);
        backButton = findViewById(R.id.backButton);

        // Setup NumberPickers with persistent black color
        setupPersistentNumberPicker(monthPicker);
        setupPersistentNumberPicker(dayPicker);
        setupPersistentNumberPicker(yearPicker);

        // Données récupérées
        Intent intent = getIntent();
        email = intent.getStringExtra("email");
        password = intent.getStringExtra("password");
        nickname = intent.getStringExtra("nickname");
        String gender = intent.getStringExtra("gender");
        // Configure date pickers
        setupDatePickers();
        updateSelectedDate();

        // Set up button listeners
        completeButton.setOnClickListener(v -> {
            if (isValidDate()) {
                int month = monthPicker.getValue() + 1; // +1 because months start at 0
                int day = dayPicker.getValue();
                int year = yearPicker.getValue();
                String selectedDate = month + "/" + day + "/" + year;

                // ✅ Création du compte avec Firebase
                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this, task -> {
                            if (task.isSuccessful()) {
                                FirebaseUser user = mAuth.getCurrentUser();
                                Toast.makeText(this, "Compte créé avec succès", Toast.LENGTH_SHORT).show();

                                // Création des données de l'utilisateur pour Firestore
                                if (user != null) {
                                    // Données utilisateur à stocker dans Firestore
                                    Map<String, Object> userData = new HashMap<>();
                                    userData.put("email", email);
                                    userData.put("nickname", nickname);
                                    userData.put("birthdate", selectedDate);
                                    userData.put("gender", gender);

                                    // Stocker dans Firestore sous la collection "users"
                                    db.collection("users").document(user.getUid())
                                            .set(userData)
                                            .addOnSuccessListener(aVoid -> {
                                                // Rediriger vers HomeActivity avec infos
                                                Intent homeIntent = new Intent(SignUp3Activity.this, HomeActivity.class);
                                                homeIntent.putExtra("email", email);
                                                homeIntent.putExtra("username", nickname);
                                                homeIntent.putExtra("birthdate", selectedDate);
                                                startActivity(homeIntent);
                                                finish();
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(SignUp3Activity.this, "Erreur lors de l'enregistrement des données utilisateur", Toast.LENGTH_SHORT).show();
                                            });
                                }

                            } else {
                                Toast.makeText(this, "Erreur: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
            } else {
                Toast.makeText(this, "Please select a valid date", Toast.LENGTH_SHORT).show();
            }
        });

        backButton.setOnClickListener(v -> finish());
    }

    private void setupPersistentNumberPicker(NumberPicker picker) {
        // Initial color setup
        setNumberPickerTextColor(picker, Color.BLACK);
        setNumberPickerDividerColor(picker, Color.BLACK);

        // Reapply colors whenever the value changes
        picker.setOnValueChangedListener((np, oldVal, newVal) -> {
            setNumberPickerTextColor(picker, Color.BLACK);
            setNumberPickerDividerColor(picker, Color.BLACK);
        });

        // Alternative approach for newer APIs
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            picker.setTextColor(Color.BLACK);
            if (picker.getChildAt(0) instanceof EditText) {
                ((EditText) picker.getChildAt(0)).setTextColor(Color.BLACK);
            }
        }
    }

    private void setNumberPickerTextColor(NumberPicker numberPicker, int color) {
        try {
            // For the selected value (EditText)
            for (int i = 0; i < numberPicker.getChildCount(); i++) {
                View child = numberPicker.getChildAt(i);
                if (child instanceof EditText) {
                    ((EditText) child).setTextColor(color);
                }
            }

            // For the wheel items (only on pre-Android 14)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                @SuppressLint("SoonBlockedPrivateApi") Field selectorWheelPaintField =
                        numberPicker.getClass().getDeclaredField("mSelectorWheelPaint");
                selectorWheelPaintField.setAccessible(true);
                ((Paint) selectorWheelPaintField.get(numberPicker)).setColor(color);
            }

            numberPicker.invalidate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setNumberPickerDividerColor(NumberPicker picker, int color) {
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                @SuppressLint("SoonBlockedPrivateApi") Field dividerField =
                        picker.getClass().getDeclaredField("mSelectionDivider");
                dividerField.setAccessible(true);
                dividerField.set(picker, new ColorDrawable(color));
                picker.invalidate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupDatePickers() {
        monthPicker.setMinValue(1);
        monthPicker.setMaxValue(12);
        monthPicker.setDisplayedValues(getResources().getStringArray(R.array.months_array));

        dayPicker.setMinValue(1);
        dayPicker.setMaxValue(31);

        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        yearPicker.setMinValue(currentYear - 100);
        yearPicker.setMaxValue(currentYear);
        yearPicker.setValue(currentYear - 18);

        monthPicker.setOnValueChangedListener((picker, oldVal, newVal) -> {
            adjustDayPicker();
            updateSelectedDate();
        });

        dayPicker.setOnValueChangedListener((picker, oldVal, newVal) -> updateSelectedDate());
        yearPicker.setOnValueChangedListener((picker, oldVal, newVal) -> {
            adjustDayPicker();
            updateSelectedDate();
        });
    }

    private void adjustDayPicker() {
        int month = monthPicker.getValue();
        int year = yearPicker.getValue();
        int maxDay = getDaysInMonth(month, year);

        if (dayPicker.getValue() > maxDay) {
            dayPicker.setValue(maxDay);
        }
        dayPicker.setMaxValue(maxDay);
    }

    private int getDaysInMonth(int month, int year) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month - 1);
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    private void updateSelectedDate() {
        int month = monthPicker.getValue();
        int day = dayPicker.getValue();
        int year = yearPicker.getValue();
        String selectedDate = month + "/" + day + "/" + year;
        selectedDateText.setText(selectedDate);
    }

    private boolean isValidDate() {
        return true;
    }
}
