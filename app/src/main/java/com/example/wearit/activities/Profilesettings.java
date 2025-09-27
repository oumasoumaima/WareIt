package com.example.wearit.activities;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import android.Manifest;  // À ajouter

import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.wearit.R;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;
import android.widget.Toast;

public class Profilesettings extends AppCompatActivity {

    private EditText nicknameEditText, bioEditText, socialLinksEditText;
    private ImageView profileImageView, editIcon;
    private ImageButton backButton;

    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri selectedImageUri;

    private FirebaseAuth mAuth;
    private FirebaseFirestore firestore;
    private StorageReference storageRef;
    private static final int REQUEST_CODE_STORAGE_PERMISSION = 100;
    private String updatedImageUrl;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profilesettings);

        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        storageRef = FirebaseStorage.getInstance().getReference();

        // Vérification des permissions pour accéder au stockage externe
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_CODE_STORAGE_PERMISSION);
        }

        initializeViews();
        backButton.setOnClickListener(v -> onBackPressed());
        editIcon.setOnClickListener(v -> openImagePicker());

        Button saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(v -> saveUserData());


        loadUserData();
    }

    private void initializeViews() {
        backButton = findViewById(R.id.back_button);
        profileImageView = findViewById(R.id.profileImageView);
        editIcon = findViewById(R.id.editIcon);

        nicknameEditText = findViewById(R.id.nicknameEditText);
        bioEditText = findViewById(R.id.bioEditText);
        socialLinksEditText = findViewById(R.id.socialLinksEditText);
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            profileImageView.setImageURI(selectedImageUri);

            uploadImageToFirebase(selectedImageUri);
        }
    }

    private void uploadImageToFirebase(Uri imageUri) {
        String uid = mAuth.getCurrentUser().getUid();
        StorageReference imageRef = storageRef.child("profile_images/" + uid + ".jpg");

        imageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    // Log pour vérifier que l'upload a bien réussi
                    Log.d("ImageUpload", "Image uploaded successfully");

                    // Récupérer l'URL de l'image téléchargée
                    imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        Log.d("ImageDownload", "Download URL: " + uri.toString());

                        // Mettre à jour Firestore avec le nouvel URL de l'image
                        String imageUrl = uri.toString();
                        updatedImageUrl = imageUrl;

                        Map<String, Object> updateMap = new HashMap<>();
                        updateMap.put("profileImageUrl", imageUrl);

                        firestore.collection("users").document(uid)
                                .set(updateMap, SetOptions.merge())
                                .addOnSuccessListener(aVoid -> {
                                    // Afficher un message de succès dans Toast
                                    Toast.makeText(Profilesettings.this, "Image URL saved successfully!", Toast.LENGTH_SHORT).show();

                                    // Recharge l'image après un délai pour assurer qu'elle est bien enregistrée
                                    profileImageView.postDelayed(this::loadUserData, 500);
                                })
                                .addOnFailureListener(e -> {
                                    Log.e("FirestoreError", "Firestore update failed: " + e.getMessage());
                                    Toast.makeText(Profilesettings.this, "Failed to save image URL.", Toast.LENGTH_SHORT).show();
                                });
                    });
                })
                .addOnFailureListener(e -> {
                    // Log pour afficher l'erreur si l'upload échoue
                    Log.e("ImageUploadError", "Upload failed: " + e.getMessage());
                    Toast.makeText(Profilesettings.this, "Image upload failed.", Toast.LENGTH_SHORT).show();
                });
    }




    private void loadUserData() {
        String uid = mAuth.getCurrentUser().getUid();

        firestore.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String nickname = documentSnapshot.getString("nickname");
                        String bio = documentSnapshot.getString("bio");
                        String socialLinks = documentSnapshot.getString("socialLinks");
                        String imageUrl = documentSnapshot.getString("profileImageUrl");

                        if (nickname != null) nicknameEditText.setText(nickname);
                        if (bio != null) bioEditText.setText(bio);
                        if (socialLinks != null) socialLinksEditText.setText(socialLinks);

                        if (imageUrl != null && !imageUrl.isEmpty()) {
                            Glide.with(this)
                                    .load(imageUrl)
                                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                                    .skipMemoryCache(true)
                                    .dontAnimate()
                                    .into(profileImageView);
                        }



                    }
                });
    }

    @Override
    protected void onPause() {
        super.onPause();

    }

    private void saveUserData() {
        String uid = mAuth.getCurrentUser().getUid();

        String nickname = nicknameEditText.getText().toString();
        String bio = bioEditText.getText().toString();
        String socialLinks = socialLinksEditText.getText().toString();

        Map<String, Object> userData = new HashMap<>();
        userData.put("nickname", nickname);
        userData.put("bio", bio);
        userData.put("socialLinks", socialLinks);


// ➕ On ajoute ceci
        if (updatedImageUrl != null) {
            userData.put("profileImageUrl", updatedImageUrl);
        }

        firestore.collection("users").document(uid)
                .set(userData, SetOptions.merge()) // ✅ ici au lieu de update()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(Profilesettings.this, "User data saved successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(Profilesettings.this, "Failed to save user data.", Toast.LENGTH_SHORT).show();
                });
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13 ou plus
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        REQUEST_CODE_STORAGE_PERMISSION);
            }
        } else {
            // Android 12 ou moins
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        REQUEST_CODE_STORAGE_PERMISSION);
            }
        }

    }


}
