package com.example.wearit.activities;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.wearit.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class SignUp1Activity extends AppCompatActivity {

    private static final String TAG = "SignUpStep1";
    private TextInputEditText emailEditText, passwordEditText, confirmPasswordEditText;
    private MaterialButton nextButton;
    private TextView loginRedirectText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.test_signup1);

        // Initialize views
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        nextButton = findViewById(R.id.nextButton);
        loginRedirectText = findViewById(R.id.loginRedirectText);

        // Set up Next button click listener
        nextButton.setOnClickListener(v -> onNextButtonClick());

        // Set up Login redirect text click listener
        loginRedirectText.setOnClickListener(v -> onLoginRedirectClick());
    }

    private void onNextButtonClick() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        // Perform validation in a background thread to avoid blocking UI thread
        new ValidateSignUpTask(email, password, confirmPassword).execute();
    }

    private void navigateToSignUp2Activity(String email, String password) {
        Intent intent = new Intent(SignUp1Activity.this, SignUp2Activity.class);
        intent.putExtra("email", email);
        intent.putExtra("password", password);
        startActivity(intent);
    }

    private void onLoginRedirectClick() {
        Intent intent = new Intent(SignUp1Activity.this, LoginActivity.class);
        startActivity(intent);
        finish();  // Close current activity to avoid returning to it
    }

    // Background task for validation
    private class ValidateSignUpTask extends AsyncTask<Void, Void, Boolean> {
        private String email, password, confirmPassword;

        ValidateSignUpTask(String email, String password, String confirmPassword) {
            this.email = email;
            this.password = password;
            this.confirmPassword = confirmPassword;
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            // Perform basic validation on the background thread
            if (email.isEmpty()) {
                return false;
            }
            if (password.isEmpty()) {
                return false;
            }
            return password.equals(confirmPassword);
        }

        @Override
        protected void onPostExecute(Boolean isValid) {
            if (isValid) {
                // Proceed to the next step if valid
                navigateToSignUp2Activity(email, password);
            } else {
                // Show appropriate error messages
                if (email.isEmpty()) {
                    emailEditText.setError("Email required");
                } else if (password.isEmpty()) {
                    passwordEditText.setError("Password required");
                } else {
                    confirmPasswordEditText.setError("Passwords don't match");
                }
            }
        }
    }
}
