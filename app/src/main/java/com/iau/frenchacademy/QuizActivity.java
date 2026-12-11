package com.iau.frenchacademy;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Multiple-choice quiz for one lesson, with instant feedback after every answer. */
public class QuizActivity extends AppCompatActivity {

    private static final int MAX_QUESTIONS = 10;
    private static final String STATE_INDEX = "index";
    private static final String STATE_SCORE = "score";
    private static final String STATE_ANSWERED = "answered";
    private static final String STATE_ORDER = "order";

    private List<Question> questions = new ArrayList<>();
    private int index = 0;
    private int score = 0;
    private boolean answered = false;
    private int categoryId;

    private TextView tvCounter, tvQuestion, tvFeedback;
    private ProgressBar quizProgress;
    private MaterialButton btnNext;
    private MaterialButton[] optionButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        categoryId = getIntent().getIntExtra(VocabularyActivity.EXTRA_CATEGORY_ID, -1);
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        Category category = db.getCategory(categoryId);
        List<Question> all = db.getQuestions(categoryId);
        if (category == null || all.isEmpty()) {
            Toast.makeText(this, "No questions for this lesson yet.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        setTitle(category.name + " Quiz");

        tvCounter = findViewById(R.id.tvCounter);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvFeedback = findViewById(R.id.tvFeedback);
        quizProgress = findViewById(R.id.quizProgress);
        btnNext = findViewById(R.id.btnNext);
        optionButtons = new MaterialButton[]{
                findViewById(R.id.btnOptionA), findViewById(R.id.btnOptionB),
                findViewById(R.id.btnOptionC), findViewById(R.id.btnOptionD)};

        // Keep the same question order after screen rotation.
        if (savedInstanceState != null && savedInstanceState.getIntegerArrayList(STATE_ORDER) != null) {
            ArrayList<Integer> order = savedInstanceState.getIntegerArrayList(STATE_ORDER);
            for (int id : order) {
                for (Question q : all) if (q.id == id) questions.add(q);
            }
            index = savedInstanceState.getInt(STATE_INDEX);
            score = savedInstanceState.getInt(STATE_SCORE);
            answered = savedInstanceState.getBoolean(STATE_ANSWERED);
        } else {
            Collections.shuffle(all);
            questions = new ArrayList<>(all.subList(0, Math.min(MAX_QUESTIONS, all.size())));
        }

        for (MaterialButton b : optionButtons) {
            b.setOnClickListener(v -> onAnswer((MaterialButton) v));
        }
        btnNext.setOnClickListener(v -> nextQuestion());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmLeave();
            }
        });

        showQuestion();
        if (answered) {
            answered = false; // re-apply the answer colours (without changing the score)
            revealAnswer(null);
            tvFeedback.setText("The answer is: " + questions.get(index).correctAnswer);
        }
    }

    private void showQuestion() {
        Question q = questions.get(index);
        tvCounter.setText("Question " + (index + 1) + " of " + questions.size() + "   •   Score: " + score);
        quizProgress.setMax(questions.size());
        quizProgress.setProgress(index);
        tvQuestion.setText(q.text);

        ColorStateList normal = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.option_default));
        int textColor = ContextCompat.getColor(this, R.color.text_primary);
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(q.options[i]);
            optionButtons[i].setEnabled(true);
            optionButtons[i].setBackgroundTintList(normal);
            optionButtons[i].setTextColor(textColor);
        }
        tvFeedback.setVisibility(View.INVISIBLE);
        btnNext.setVisibility(View.INVISIBLE);
        btnNext.setText(index == questions.size() - 1 ? R.string.finish : R.string.next);
        answered = false;
    }

    private void onAnswer(MaterialButton chosen) {
        if (answered) return;
        Question q = questions.get(index);
        boolean correct = chosen.getText().toString().equals(q.correctAnswer);
        if (correct) score++;
        revealAnswer(chosen);

        tvFeedback.setText(correct ? "✅ Correct! Très bien!" : "❌ Not quite. The answer is: " + q.correctAnswer);
        tvFeedback.setTextColor(ContextCompat.getColor(this, correct ? R.color.correct_green : R.color.wrong_red));
        tvCounter.setText("Question " + (index + 1) + " of " + questions.size() + "   •   Score: " + score);
    }

    /** Colours the correct option green and a wrong choice red, then shows the Next button. */
    private void revealAnswer(MaterialButton chosen) {
        answered = true;
        Question q = questions.get(index);
        ColorStateList green = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.correct_green));
        ColorStateList red = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.wrong_red));
        int white = ContextCompat.getColor(this, R.color.white);

        for (MaterialButton b : optionButtons) {
            b.setEnabled(false);
            if (b.getText().toString().equals(q.correctAnswer)) {
                b.setBackgroundTintList(green);
                b.setTextColor(white);
            } else if (b == chosen) {
                b.setBackgroundTintList(red);
                b.setTextColor(white);
            }
        }
        tvFeedback.setVisibility(View.VISIBLE);
        btnNext.setVisibility(View.VISIBLE);
    }

    private void nextQuestion() {
        if (index < questions.size() - 1) {
            index++;
            showQuestion();
        } else {
            Intent i = new Intent(this, ResultActivity.class);
            i.putExtra(VocabularyActivity.EXTRA_CATEGORY_ID, categoryId);
            i.putExtra(ResultActivity.EXTRA_SCORE, score);
            i.putExtra(ResultActivity.EXTRA_TOTAL, questions.size());
            startActivity(i);
            finish();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        ArrayList<Integer> order = new ArrayList<>();
        for (Question q : questions) order.add(q.id);
        outState.putIntegerArrayList(STATE_ORDER, order);
        outState.putInt(STATE_INDEX, index);
        outState.putInt(STATE_SCORE, score);
        outState.putBoolean(STATE_ANSWERED, answered);
    }

    @Override
    public boolean onSupportNavigateUp() {
        confirmLeave();
        return true;
    }

    private void confirmLeave() {
        new AlertDialog.Builder(this)
                .setTitle("Leave the quiz?")
                .setMessage("Your progress in this quiz will not be saved.")
                .setPositiveButton("Leave", (d, w) -> finish())
                .setNegativeButton("Stay", null)
                .show();
    }
}
