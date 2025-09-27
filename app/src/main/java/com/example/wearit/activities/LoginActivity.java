package com.example.wearit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.wearit.activities.HomeActivity;
import com.example.wearit.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText usernameEditText, passwordEditText;
    private Button loginButton;
    private TextView signUpRedirectText; // Nouvelle vue pour la redirection

    private static final String TAG = "LoginInfo";
    private FirebaseAuth mAuth;  // Déclaration de FirebaseAuth

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialisation de FirebaseAuth
        mAuth = FirebaseAuth.getInstance();

        // Lier les vues
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        signUpRedirectText = findViewById(R.id.signUpRedirectText); // Assurez-vous d'avoir cet ID dans votre XML

        // Gestionnaire de clic pour le bouton de connexion
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = usernameEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                Log.d(TAG, "Email: " + email);
                Log.d(TAG, "Password: " + password);

                // 🔒 Connexion avec Firebase Authentication
                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(LoginActivity.this, task -> {
                            if (task.isSuccessful()) {
                                // Connexion réussie, on récupère l'utilisateur courant
                                FirebaseUser user = mAuth.getCurrentUser();
                                if (user != null) {
                                    // 👉 Lancement de HomeActivity avec email et username (email comme username)
                                    Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                                    intent.putExtra("username", user.getEmail());  // Utilisation de l'email comme username
                                    intent.putExtra("email", user.getEmail());  // On passe l'email également
                                    startActivity(intent);
                                    finish();  // Optionnel : empêche de revenir à la page de login
                                }
                            } else {
                                Toast.makeText(LoginActivity.this, "Authentication failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
            }
        });

        // Gestionnaire de clic pour la redirection vers l'inscription
        signUpRedirectText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Redirection vers SignUp1Activity
                startActivity(new Intent(LoginActivity.this, SignUp1Activity.class));
                // Optionnel : fermer cette activité pour éviter de revenir en arrière
                // finish();
            }
        });
    }
}
