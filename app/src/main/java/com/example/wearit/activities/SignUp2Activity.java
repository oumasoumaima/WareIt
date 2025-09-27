package com.example.wearit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.wearit.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class SignUp2Activity extends AppCompatActivity {

    private TextInputEditText nicknameEditText;
    private RadioGroup genderRadioGroup;
    private MaterialButton nextButton;
    private TextView backText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.test_signup2);

        nicknameEditText = findViewById(R.id.nicknameEditText);
        genderRadioGroup = findViewById(R.id.genderRadioGroup);
        nextButton = findViewById(R.id.nextButton);
        backText = findViewById(R.id.backText);

        nextButton.setOnClickListener(v -> {
            String nickname = nicknameEditText.getText().toString().trim();
            int selectedId = genderRadioGroup.getCheckedRadioButtonId();

            if (nickname.isEmpty()) {
                nicknameEditText.setError("Please enter a nickname");
                return;
            }

            if (selectedId == -1) {
                Toast.makeText(this, "Please select a gender", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton selectedRadio = findViewById(selectedId);
            String gender = selectedRadio.getText().toString();


            // Récupérer les données de SignUp1Activity
            Intent intent = getIntent();
            String email = intent.getStringExtra("email");
            String password = getIntent().getStringExtra("password");

            // Log for debug
            Log.d("SignUp2", "Nickname: " + nickname);
            Log.d("SignUp2", "Gender: " + gender);

            // ✅ Pass to next activity (SignUp3Activity)
            Intent newIntent = new Intent(SignUp2Activity.this, SignUp3Activity.class);
            newIntent.putExtra("nickname", nickname);
            newIntent.putExtra("email", email);
            newIntent.putExtra("password", password);
            newIntent.putExtra("gender", gender);
            startActivity(newIntent);

        });

        backText.setOnClickListener(v -> {
            finish(); // Retour à l'étape 1
        });
    }
}
