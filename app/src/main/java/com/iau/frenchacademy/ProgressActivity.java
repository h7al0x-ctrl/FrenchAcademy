package com.iau.frenchacademy;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.List;

/** Shows completed lessons, remaining lessons and quiz history. */
public class ProgressActivity extends AppCompatActivity {

    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);
        setTitle(R.string.progress);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        db = DatabaseHelper.getInstance(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        int total = db.getCategoryCount();
        int done = db.getCompletedCount();
        int average = db.getAverageScore();
        int percent = total == 0 ? 0 : Math.round(done * 100f / total);

        ((TextView) findViewById(R.id.tvPercent)).setText(percent + "%");
        ProgressBar bar = findViewById(R.id.progressOverall);
        bar.setMax(Math.max(total, 1));
        bar.setProgress(done);
        ((TextView) findViewById(R.id.tvCompleted)).setText(String.valueOf(done));
        ((TextView) findViewById(R.id.tvRemaining)).setText(String.valueOf(total - done));
        ((TextView) findViewById(R.id.tvQuizzes)).setText(String.valueOf(db.getQuizCount()));
        ((TextView) findViewById(R.id.tvAverage)).setText(average < 0 ? "—" : average + "%");

        LayoutInflater inflater = LayoutInflater.from(this);
        int green = ContextCompat.getColor(this, R.color.correct_green);
        int grey = ContextCompat.getColor(this, R.color.text_secondary);
        int blue = ContextCompat.getColor(this, R.color.french_blue);

        // Lessons
        LinearLayout lessons = findViewById(R.id.lessonContainer);
        lessons.removeAllViews();
        for (Category c : db.getCategories()) {
            View row = inflater.inflate(R.layout.item_progress, lessons, false);
            ((TextView) row.findViewById(R.id.tvTitle)).setText(c.icon + "  " + c.name);
            ((TextView) row.findViewById(R.id.tvSubtitle)).setText(
                    c.bestScore >= 0 ? "Best score: " + c.bestScore + "%" : "No quiz taken yet");
            TextView right = row.findViewById(R.id.tvRight);
            right.setText(c.completed ? "Completed ✅" : "In progress");
            right.setTextColor(c.completed ? green : grey);
            lessons.addView(row);
        }

        // Recent quiz results
        LinearLayout results = findViewById(R.id.resultContainer);
        results.removeAllViews();
        List<QuizResult> recent = db.getRecentResults(10);
        if (recent.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.no_results);
            empty.setTextColor(grey);
            empty.setPadding(4, 8, 4, 8);
            results.addView(empty);
        }
        for (QuizResult r : recent) {
            View row = inflater.inflate(R.layout.item_progress, results, false);
            ((TextView) row.findViewById(R.id.tvTitle)).setText(r.categoryName);
            ((TextView) row.findViewById(R.id.tvSubtitle)).setText(r.date + "  •  " + r.score + "/" + r.total);
            TextView right = row.findViewById(R.id.tvRight);
            right.setText(r.percent() + "%");
            right.setTextColor(r.percent() >= DatabaseHelper.PASS_PERCENT ? green : blue);
            results.addView(row);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
