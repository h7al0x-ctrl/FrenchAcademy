package com.iau.frenchacademy;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/** Shows the quiz score and saves it to the QuizResults table. */
public class ResultActivity extends AppCompatActivity {

    public static final String EXTRA_SCORE = "score";
    public static final String EXTRA_TOTAL = "total";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        setTitle(R.string.results);

        int categoryId = getIntent().getIntExtra(VocabularyActivity.EXTRA_CATEGORY_ID, -1);
        int score = getIntent().getIntExtra(EXTRA_SCORE, 0);
        int total = getIntent().getIntExtra(EXTRA_TOTAL, 0);
        int percent = total == 0 ? 0 : Math.round(score * 100f / total);

        DatabaseHelper db = DatabaseHelper.getInstance(this);
        // Save only once (not again after a screen rotation).
        if (savedInstanceState == null && categoryId != -1) {
            db.saveQuizResult(categoryId, score, total);
        }
        Category category = db.getCategory(categoryId);

        String emoji, title, message;
        if (percent == 100) {
            emoji = "🏆"; title = "Parfait!"; message = "A perfect score! You know this lesson very well.";
        } else if (percent >= DatabaseHelper.PASS_PERCENT) {
            emoji = "🎉"; title = "Très bien!"; message = "Great job — this lesson is now marked as completed.";
        } else {
            emoji = "💪"; title = "Continue!";
            message = "Keep practicing! Score " + DatabaseHelper.PASS_PERCENT + "% or more to complete this lesson.";
        }

        ((TextView) findViewById(R.id.tvEmoji)).setText(emoji);
        ((TextView) findViewById(R.id.tvTitle)).setText(title);
        ((TextView) findViewById(R.id.tvLesson)).setText(category != null ? category.name + " quiz" : "");
        ((TextView) findViewById(R.id.tvPercent)).setText(percent + "%");
        ((TextView) findViewById(R.id.tvCorrect)).setText("✔ Correct\n" + score);
        ((TextView) findViewById(R.id.tvWrong)).setText("✘ Incorrect\n" + (total - score));
        ((TextView) findViewById(R.id.tvMessage)).setText(message + "\n\nYou answered " + score + " out of " + total + " questions correctly.");

        findViewById(R.id.btnRetry).setOnClickListener(v -> {
            Intent i = new Intent(this, QuizActivity.class);
            i.putExtra(VocabularyActivity.EXTRA_CATEGORY_ID, categoryId);
            startActivity(i);
            finish();
        });

        findViewById(R.id.btnReview).setOnClickListener(v -> {
            Intent i = new Intent(this, VocabularyActivity.class);
            i.putExtra(VocabularyActivity.EXTRA_CATEGORY_ID, categoryId);
            startActivity(i);
            finish();
        });

        findViewById(R.id.btnHome).setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
            finish();
        });
    }
}
