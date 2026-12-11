package com.iau.frenchacademy;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

/**
 * Shows the lesson categories. In normal mode a tap opens the vocabulary lesson;
 * in quiz mode (opened from "Quiz" on the home screen) a tap starts that lesson's quiz.
 */
public class LessonActivity extends AppCompatActivity {

    public static final String EXTRA_MODE = "mode";
    public static final String MODE_QUIZ = "quiz";

    private DatabaseHelper db;
    private ListView listView;
    private boolean quizMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = DatabaseHelper.getInstance(this);
        quizMode = MODE_QUIZ.equals(getIntent().getStringExtra(EXTRA_MODE));
        setTitle(quizMode ? R.string.choose_quiz : R.string.lessons);

        TextView header = findViewById(R.id.tvHeader);
        header.setText(quizMode
                ? "Pick a topic to test yourself:"
                : "Choose a lesson. Pass its quiz with " + DatabaseHelper.PASS_PERCENT + "% or more to complete it ✅");

        listView = findViewById(R.id.listView);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Category c = (Category) parent.getItemAtPosition(position);
            Intent i = new Intent(this, quizMode ? QuizActivity.class : VocabularyActivity.class);
            i.putExtra(VocabularyActivity.EXTRA_CATEGORY_ID, c.id);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        listView.setAdapter(new CategoryAdapter(this, db.getCategories()));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private static class CategoryAdapter extends ArrayAdapter<Category> {
        CategoryAdapter(Context context, List<Category> items) {
            super(context, 0, items);
        }

        @NonNull
        @Override
        public View getView(int position, View convertView, @NonNull ViewGroup parent) {
            View v = convertView != null ? convertView
                    : LayoutInflater.from(getContext()).inflate(R.layout.item_lesson, parent, false);
            Category c = getItem(position);
            if (c == null) return v;

            ((TextView) v.findViewById(R.id.tvIcon)).setText(c.icon);
            ((TextView) v.findViewById(R.id.tvName)).setText(c.name);
            ((TextView) v.findViewById(R.id.tvDesc)).setText(c.description);

            String meta = c.wordCount + " words";
            if (c.bestScore >= 0) meta += "  •  Best score " + c.bestScore + "%";
            ((TextView) v.findViewById(R.id.tvMeta)).setText(meta);
            ((TextView) v.findViewById(R.id.tvStatus)).setText(c.completed ? "✅" : "›");
            return v;
        }
    }
}
