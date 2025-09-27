package com.example.wearit.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.wearit.R;
import com.example.wearit.activities.database.AppDatabase;
import com.example.wearit.models.ClothingItem;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

public class addclothes extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int CAMERA_REQUEST_CODE = 2;

    private EditText editTextClothingName;
    private ImageView imageViewClothingImage;
    private Button buttonSaveClothing;
    private Spinner spinnerSeason, spinnerOccasion, spinnerCategory;
    private ImageView imageViewColorCircle;

    private Uri imageUri;
    private byte[] imageBytes = null;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_addclothes2);

        // Initialize views
        editTextClothingName = findViewById(R.id.editTextClothingName);
        imageViewClothingImage = findViewById(R.id.imageViewClothingImage);
        buttonSaveClothing = findViewById(R.id.buttonSaveClothing);
        spinnerSeason = findViewById(R.id.spinnerSeason);
        spinnerOccasion = findViewById(R.id.spinnerOccasion);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        imageViewColorCircle = findViewById(R.id.colorCircle);

        // Spinner adapter
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.season_array,
                R.layout.spinner_item
        );
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerSeason.setAdapter(adapter);

        ArrayAdapter<CharSequence> occasionAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.occasion_array,
                R.layout.spinner_item_compact // We'll create this
        );
        occasionAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_compact);
        spinnerOccasion.setAdapter(occasionAdapter);

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.category_array,
                R.layout.spinner_item_compact
        );
        categoryAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_compact);
        spinnerCategory.setAdapter(categoryAdapter);
        // Initialize Room database
        db = AppDatabase.getInstance(this);

        // Image chooser
        imageViewClothingImage.setOnClickListener(v -> {
            String[] options = {"Choose from Gallery", "Take Photo"};
            AlertDialog.Builder builder = new AlertDialog.Builder(addclothes.this);
            builder.setTitle("Select Image")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) openGallery();
                        else openCamera();
                    }).show();
        });

        // Save
        buttonSaveClothing.setOnClickListener(v -> saveClothingItem());

        // Color picker
        imageViewColorCircle.setOnClickListener(v -> openColorPicker());
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }


    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, CAMERA_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == PICK_IMAGE_REQUEST) {
                imageUri = data.getData();
                imageViewClothingImage.setImageURI(imageUri);
            } else if (requestCode == CAMERA_REQUEST_CODE) {
                Bitmap photo = (Bitmap) data.getExtras().get("data");
                imageViewClothingImage.setImageBitmap(photo);
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                photo.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
                imageBytes = bytes.toByteArray();
            }
        }
    }

    private void saveClothingItem() {
        String name = editTextClothingName.getText().toString().trim();
        String season = spinnerSeason.getSelectedItem().toString();
        String occasion = spinnerOccasion.getSelectedItem().toString();
        String category = spinnerCategory.getSelectedItem().toString();
        String color = String.valueOf(getColorFromImageView(imageViewColorCircle));
        int timesWorn = 0;
        long currentTime = System.currentTimeMillis();

        // Read image from URI if chosen from gallery
        if (imageUri != null && imageBytes == null) {
            try (InputStream inputStream = getContentResolver().openInputStream(imageUri);
                 ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {

                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) != -1) {
                    byteArrayOutputStream.write(buffer, 0, length);
                }
                imageBytes = byteArrayOutputStream.toByteArray();

            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        if (name.isEmpty() || season.isEmpty() || color.isEmpty() || occasion.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        ClothingItem newItem = new ClothingItem(name, season, color, occasion, imageBytes, timesWorn, currentTime, category);

        new Thread(() -> {
            db.clothingItemDao().insert(newItem);
            runOnUiThread(() -> {
                Toast.makeText(addclothes.this, "Clothing item added", Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    private int getColorFromImageView(ImageView imageView) {
        Drawable background = imageView.getBackground();
        if (background instanceof ColorDrawable) {
            return ((ColorDrawable) background).getColor();
        } else {
            Log.e("addclothes", "Le fond n'est pas un ColorDrawable");
            return Color.WHITE;
        }
    }

    private void openColorPicker() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select a Color");

        final SeekBar seekBarRed = new SeekBar(this);
        final SeekBar seekBarGreen = new SeekBar(this);
        final SeekBar seekBarBlue = new SeekBar(this);

        seekBarRed.setMax(255);
        seekBarGreen.setMax(255);
        seekBarBlue.setMax(255);

        seekBarRed.setProgress(0);
        seekBarGreen.setProgress(0);
        seekBarBlue.setProgress(0);

        final ImageView previewColor = new ImageView(this);
        previewColor.setLayoutParams(new ViewGroup.LayoutParams(200, 200));
        previewColor.setBackgroundColor(Color.BLACK);

        SeekBar.OnSeekBarChangeListener colorChangeListener = new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int red = seekBarRed.getProgress();
                int green = seekBarGreen.getProgress();
                int blue = seekBarBlue.getProgress();
                int selectedColor = Color.rgb(red, green, blue);
                previewColor.setBackgroundColor(selectedColor);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        };

        seekBarRed.setOnSeekBarChangeListener(colorChangeListener);
        seekBarGreen.setOnSeekBarChangeListener(colorChangeListener);
        seekBarBlue.setOnSeekBarChangeListener(colorChangeListener);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 30, 30, 30);

        layout.addView(makeLabeledSeekBar("Red", seekBarRed));
        layout.addView(makeLabeledSeekBar("Green", seekBarGreen));
        layout.addView(makeLabeledSeekBar("Blue", seekBarBlue));
        layout.addView(previewColor);

        builder.setView(layout);

        builder.setPositiveButton("OK", (dialog, which) -> {
            int selectedColor = Color.rgb(seekBarRed.getProgress(), seekBarGreen.getProgress(), seekBarBlue.getProgress());
            imageViewColorCircle.setBackgroundColor(selectedColor);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private LinearLayout makeLabeledSeekBar(String label, SeekBar seekBar) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        TextView textView = new TextView(this);
        textView.setText(label);
        layout.addView(textView);
        layout.addView(seekBar);

        return layout;
    }
}
