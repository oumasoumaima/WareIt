package com.example.wearit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.wearit.R;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.test); // Assurez-vous que votre layout XML est correct


        // Obtenez le bouton et ajoutez un OnClickListener pour rediriger vers SignUp1Activity
        Button signUpButton = findViewById(R.id.signUpButton); // Assurez-vous que l'ID du bouton est correct
        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SignUp1Activity.class);
                startActivity(intent);
            }
        });
    }
}
