package com.iau.frenchacademy;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/** Home screen: greeting, overall progress and the main menu. */
public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextView tvGreeting, tvOverall;
    private ProgressBar progressOverall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = DatabaseHelper.getInstance(this);
        ReminderService.createChannel(this);

        tvGreeting = findViewById(R.id.tvGreeting);
        tvOverall = findViewById(R.id.tvOverall);
        progressOverall = findViewById(R.id.progressOverall);

        // Explicit intents to each section
        findViewById(R.id.cardLessons).setOnClickListener(v ->
                startActivity(new Intent(this, LessonActivity.class)));

        findViewById(R.id.cardQuiz).setOnClickListener(v -> {
            Intent i = new Intent(this, LessonActivity.class);
            i.putExtra(LessonActivity.EXTRA_MODE, LessonActivity.MODE_QUIZ);
            startActivity(i);
        });

        findViewById(R.id.cardFavorites).setOnClickListener(v ->
                startActivity(new Intent(this, FavoritesActivity.class)));

        findViewById(R.id.cardProgress).setOnClickListener(v ->
                startActivity(new Intent(this, ProgressActivity.class)));

        findViewById(R.id.cardProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        User user = db.getUser();
        String name = (user != null && user.name != null && !user.name.trim().isEmpty())
                ? user.name : "Learner";
        tvGreeting.setText("Bonjour, " + name + "! 👋");

        int total = db.getCategoryCount();
        int done = db.getCompletedCount();
        progressOverall.setMax(Math.max(total, 1));
        progressOverall.setProgress(done);
        tvOverall.setText(done + " of " + total + " lessons completed");
    }
}
