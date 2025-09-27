package com.example.wearit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.wearit.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class Gender extends AppCompatActivity {

    private TextView femaleOption, maleOption, ratherNotSayOption;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gender);

        femaleOption = findViewById(R.id.femaleOption);
        maleOption = findViewById(R.id.maleOption);
        ratherNotSayOption = findViewById(R.id.ratherNotSayOption);

        // Handle Female Option Click
        femaleOption.setOnClickListener(v -> {
            updateGenderSelection(femaleOption, maleOption, ratherNotSayOption, "Female");
        });

        // Handle Male Option Click
        maleOption.setOnClickListener(v -> {
            updateGenderSelection(maleOption, femaleOption, ratherNotSayOption, "Male");
        });

        // Handle Rather Not Say Option Click
        ratherNotSayOption.setOnClickListener(v -> {
            updateGenderSelection(ratherNotSayOption, femaleOption, maleOption, "Rather not say");
        });

        // Back button click
        findViewById(R.id.backButtonGender).setOnClickListener(v -> {
            onBackPressed();
        });
    }

    // Update the selected gender, update Firebase, and return it to the Personalinfo Activity
    private void updateGenderSelection(TextView selectedOption, TextView unselectedOption1, TextView unselectedOption2, String gender) {
        // Update backgrounds
        selectedOption.setBackgroundResource(R.drawable.gender_option_selected);
        unselectedOption1.setBackgroundResource(R.drawable.gender_option_unselected);
        unselectedOption2.setBackgroundResource(R.drawable.gender_option_unselected);

        // Update the gender in Firestore
        updateGenderInFirebase(gender);

        // Pass the selected gender back to Personalinfo Activity
        Intent resultIntent = new Intent();
        resultIntent.putExtra("selectedGender", gender);
        setResult(RESULT_OK, resultIntent);

        // Go back to the Personalinfo Activity
        finish();
    }

    // Update the user's gender in Firebase Firestore
    private void updateGenderInFirebase(String gender) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        String uid = auth.getCurrentUser().getUid();

        // Update the gender in the user's document in Firestore
        db.collection("users").document(uid)
                .update("gender", gender)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(Gender.this, "Gender updated successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(Gender.this, "Failed to update gender. Please try again.", Toast.LENGTH_SHORT).show();
                });
    }
}
