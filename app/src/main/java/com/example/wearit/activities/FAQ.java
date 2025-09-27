package com.example.wearit.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.EditText;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AppCompatActivity;

import com.example.wearit.R;

public class FAQ extends AppCompatActivity {

    // Declare views
    private LinearLayout faqItem1, faqItem2, faqItem3, faqItem4;
    private TextView answer1, answer2, answer3, answer4;
    private ImageButton thumbsUp, thumbsDown;
    private EditText searchBar;
    private TextView question1, question2, question3, question4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faq); // Make sure the XML filename is correct
        ImageButton backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> {
            onBackPressed();
        });
        // Initialize views
        faqItem1 = findViewById(R.id.faq_item_1);
        faqItem2 = findViewById(R.id.faq_item_2);
        faqItem3 = findViewById(R.id.faq_item_3);
        faqItem4 = findViewById(R.id.faq_item_4);

        answer1 = findViewById(R.id.answer_1);
        answer2 = findViewById(R.id.answer_2);
        answer3 = findViewById(R.id.answer_3);
        answer4 = findViewById(R.id.answer_4);

        thumbsUp = findViewById(R.id.thumbs_up);
        thumbsDown = findViewById(R.id.thumbs_down);

        question1 = findViewById(R.id.question_1);
        question2 = findViewById(R.id.question_2);
        question3 = findViewById(R.id.question_3);
        question4 = findViewById(R.id.question_4);

        searchBar = findViewById(R.id.faq_search_bar);

        // Setup toggle for each FAQ item
        setupToggle(faqItem1, answer1);
        setupToggle(faqItem2, answer2);
        setupToggle(faqItem3, answer3);
        setupToggle(faqItem4, answer4);

        // Setup thumbs up/down actions
        thumbsUp.setOnClickListener(v -> {
            thumbsUp.setColorFilter(Color.GREEN, PorterDuff.Mode.SRC_IN);
            thumbsDown.setColorFilter(Color.GRAY, PorterDuff.Mode.SRC_IN); // reset
        });

        thumbsDown.setOnClickListener(v -> {
            thumbsDown.setColorFilter(Color.RED, PorterDuff.Mode.SRC_IN);
            thumbsUp.setColorFilter(Color.GRAY, PorterDuff.Mode.SRC_IN); // reset
        });

        // Setup search bar logic
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterFAQs(s.toString().toLowerCase());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // Method to toggle visibility of answer
    private void setupToggle(LinearLayout faqItem, TextView answer) {
        faqItem.setOnClickListener(v -> {
            if (answer.getVisibility() == View.GONE) {
                answer.setVisibility(View.VISIBLE);
            } else {
                answer.setVisibility(View.GONE);
            }
        });
    }

    // Method to filter FAQs based on query
    private void filterFAQs(String query) {
        boolean match1 = question1.getText().toString().toLowerCase().contains(query);
        boolean match2 = question2.getText().toString().toLowerCase().contains(query);
        boolean match3 = question3.getText().toString().toLowerCase().contains(query);
        boolean match4 = question4.getText().toString().toLowerCase().contains(query);

        faqItem1.setVisibility(match1 ? View.VISIBLE : View.GONE);
        faqItem2.setVisibility(match2 ? View.VISIBLE : View.GONE);
        faqItem3.setVisibility(match3 ? View.VISIBLE : View.GONE);
        faqItem4.setVisibility(match4 ? View.VISIBLE : View.GONE);
    }
}
