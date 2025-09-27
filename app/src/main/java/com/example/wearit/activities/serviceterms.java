package com.example.wearit.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.wearit.R;

public class serviceterms extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_serviceterms);


    }

    public void showConfirmationDialog(View view) {
        // Create AlertDialog with custom theme
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.CustomDialog);

        // Set the message and customize the buttons
        builder.setMessage("Are you sure you want to accept the Terms? 🥳")
                .setCancelable(false)


                // Custom "Yes" button
                .setPositiveButton("Absolutely, I'm in! 💖", (dialog, id) -> {
                    Toast.makeText(this, "Welcome to our awesome community! 🎉", Toast.LENGTH_SHORT).show();
                })

                // Custom "No" button
                .setNegativeButton("No, take me back! 😔", (dialog, id) -> {
                    dialog.dismiss();
                });

        // Create and show the alert dialog
        AlertDialog alert = builder.create();
        alert.show();
    }
}
