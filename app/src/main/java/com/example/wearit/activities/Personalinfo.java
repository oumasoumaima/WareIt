package com.example.wearit.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.wearit.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class Personalinfo extends AppCompatActivity {

    private TextView genderField;
    private TextView birthdayField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_personalinfo);

        genderField = findViewById(R.id.gender);
        birthdayField = findViewById(R.id.birthday);
        ImageView genderArrow = findViewById(R.id.gender_arrow);
        ImageView birthdayArrow = findViewById(R.id.birthday_arrow);

        // Récupération des données depuis Firestore
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String email = documentSnapshot.getString("email");
                            String gender = documentSnapshot.getString("gender");
                            String birthday = documentSnapshot.getString("birthdate");

                            // Mettre à jour les TextViews avec les données de Firebase
                            TextView emailField = findViewById(R.id.email);
                            emailField.setText(email != null ? email : "Non défini");
                            genderField.setText(gender != null ? gender : "Non défini");
                            birthdayField.setText(birthday != null ? birthday : "Non défini");
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Gérer les erreurs ici si besoin
                    });
        }

        // Genre
        genderArrow.setOnClickListener(v -> {
            startActivityForResult(new Intent(Personalinfo.this, Gender.class), 1);
        });

        // Date de naissance
        birthdayArrow.setOnClickListener(v -> {
            startActivityForResult(new Intent(Personalinfo.this, Birthdatechange.class), 2);
        });

        // Email
        TextView emailField = findViewById(R.id.email);
        emailField.setOnClickListener(v -> {
            BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(Personalinfo.this);
            View bottomSheetView = LayoutInflater.from(Personalinfo.this)
                    .inflate(R.layout.activity_emailchange, null);

            // Nous n'affichons plus l'email par défaut, mais celui de Firebase
            Button changeBtn = bottomSheetView.findViewById(R.id.changeButton);
            changeBtn.setOnClickListener(v1 -> {
                EditText editText = new EditText(Personalinfo.this);
                editText.setHint("Entrez votre nouvel email");

                AlertDialog.Builder builder = new AlertDialog.Builder(Personalinfo.this);
                builder.setTitle("Changer votre email")
                        .setMessage("Entrez votre nouvel email ci-dessous")
                        .setView(editText)
                        .setPositiveButton("Confirmer", (dialog, which) -> {
                            String newEmail = editText.getText().toString();
                            updateEmail(newEmail);
                            bottomSheetDialog.dismiss();
                        })
                        .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss());

                builder.create().show();
            });

            bottomSheetDialog.setContentView(bottomSheetView);
            bottomSheetDialog.show();
        });

        // Bouton retour
        ImageButton backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> onBackPressed());
    }

    private void updateEmail(String newEmail) {
        SharedPreferences preferences = getSharedPreferences("UserPreferences", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("user_email", newEmail);
        editor.apply();

        // Mettre à jour l’UI
        TextView emailField = findViewById(R.id.email);
        emailField.setText(newEmail);

        // Mettre à jour Firestore
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(currentUser.getUid())
                    .update("email", newEmail);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK) {
            String selectedGender = data.getStringExtra("selectedGender");
            if (selectedGender != null) {
                genderField.setText(selectedGender);
            }
        }

        if (requestCode == 2 && resultCode == RESULT_OK) {
            String selectedBirthday = data.getStringExtra("SELECTED_BIRTHDAY");
            if (selectedBirthday != null) {
                birthdayField.setText(selectedBirthday);
            }
        }
    }
}
