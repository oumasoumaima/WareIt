package com.example.wearit.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.wearit.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class Birthdatechange extends AppCompatActivity {

    private EditText birthdayEditText;
    private ImageButton backButton;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_birthdatechange);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Initialiser les vues
        birthdayEditText = findViewById(R.id.birthday_input);
        backButton = findViewById(R.id.backButtonGender);

        // Empêcher l'affichage du clavier et afficher le calendrier
        birthdayEditText.setShowSoftInputOnFocus(false);  // Empêche le clavier de s'afficher

        // Afficher le calendrier lors du clic sur le champ EditText
        birthdayEditText.setOnClickListener(v -> showDatePicker());

        // Configurer le bouton de retour
        backButton.setOnClickListener(v -> onBackPressed());
    }

    private void showDatePicker() {
        // Obtenez la date actuelle
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // Afficher un Toast pour vérifier la date actuelle
        Toast.makeText(Birthdatechange.this, "Date actuelle : " + day + "/" + (month + 1) + "/" + year, Toast.LENGTH_SHORT).show();

        // Créez un DatePickerDialog
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                Birthdatechange.this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Mettre à jour l'EditText avec la date sélectionnée
                    String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    birthdayEditText.setText(selectedDate);

                    // Afficher un Toast pour vérifier la date sélectionnée
                    Toast.makeText(Birthdatechange.this, "Date sélectionnée : " + selectedDate, Toast.LENGTH_SHORT).show();

                    // Créer un Intent pour renvoyer la date à l'activité PersonalInfo
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("SELECTED_BIRTHDAY", selectedDate);
                    setResult(RESULT_OK, resultIntent);

                    // Appeler la méthode pour enregistrer la date dans Firebase
                    Toast.makeText(Birthdatechange.this, "Enregistrement de la date dans Firebase", Toast.LENGTH_SHORT).show();
                    updateBirthdateInFirebase(selectedDate);

                    finish();  // Fermer cette activité et renvoyer le résultat à PersonalInfo
                },
                year, month, day
        );

        // Afficher un Toast juste avant d'afficher le DatePickerDialog
        Toast.makeText(Birthdatechange.this, "Affichage du DatePickerDialog", Toast.LENGTH_SHORT).show();

        // Afficher le DatePickerDialog
        datePickerDialog.show();
    }




    private void updateBirthdateInFirebase(String birthdate) {
        // Récupérer l'ID de l'utilisateur connecté
        String userId = mAuth.getCurrentUser().getUid();

        // Affiche un toast pour vérifier l'ID de l'utilisateur
        Toast.makeText(Birthdatechange.this, "User ID: " + userId, Toast.LENGTH_SHORT).show();

        // Convertir la date du format jour/mois/année vers mois/jour/année
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("d/M/yyyy"); // format de la date entrée
            SimpleDateFormat outputFormat = new SimpleDateFormat("M/d/yyyy"); // format de la date attendu par Firebase

            // Convertir la chaîne de caractères en Date
            Date date = inputFormat.parse(birthdate);

            // Formater la date selon le format de Firebase
            String formattedDate = outputFormat.format(date);

            // Utilise updateChildren() pour mettre à jour la date de naissance dans Firebase
            DatabaseReference userRef = mDatabase.child("users").child(userId);
            Map<String, Object> updates = new HashMap<>();
            updates.put("birthdate", formattedDate);

            // Met à jour la valeur
            userRef.updateChildren(updates)
                    .addOnSuccessListener(aVoid -> {
                        // Toast pour indiquer que la mise à jour est un succès
                        Toast.makeText(Birthdatechange.this, "Date de naissance mise à jour dans Firebase !", Toast.LENGTH_SHORT).show();

                        // Vérifier si la date a bien été mise à jour
                        userRef.child("birthdate").addValueEventListener(new ValueEventListener() {
                            @Override
                            public void onDataChange(DataSnapshot dataSnapshot) {
                                String updatedDate = dataSnapshot.getValue(String.class);
                                Toast.makeText(Birthdatechange.this, "Nouvelle date de naissance : " + updatedDate, Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onCancelled(DatabaseError databaseError) {
                                Toast.makeText(Birthdatechange.this, "Erreur lors de la lecture de la date", Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .addOnFailureListener(e -> {
                        // Si l'écriture échoue, afficher un toast d'erreur
                        Toast.makeText(Birthdatechange.this, "Erreur lors de la mise à jour dans Firebase.", Toast.LENGTH_SHORT).show();
                    });
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(Birthdatechange.this, "Erreur de formatage de la date.", Toast.LENGTH_SHORT).show();
        }
    }


}
