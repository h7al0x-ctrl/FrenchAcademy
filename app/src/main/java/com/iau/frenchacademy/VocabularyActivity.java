package com.iau.frenchacademy;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

/** Shows the words of one lesson with pronunciation and favorite buttons. */
public class VocabularyActivity extends AppCompatActivity implements WordAdapter.Listener {

    public static final String EXTRA_CATEGORY_ID = "category_id";

    private DatabaseHelper db;
    private FrenchSpeaker speaker;
    private WordAdapter adapter;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vocabulary);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = DatabaseHelper.getInstance(this);
        speaker = new FrenchSpeaker(this);
        categoryId = getIntent().getIntExtra(EXTRA_CATEGORY_ID, -1);

        Category category = db.getCategory(categoryId);
        if (category == null) {
            finish();
            return;
        }
        setTitle(category.name);
        ((TextView) findViewById(R.id.tvIcon)).setText(category.icon);
        ((TextView) findViewById(R.id.tvTitle)).setText(category.name);
        db.markLessonStudied(categoryId);

        findViewById(R.id.btnStartQuiz).setOnClickListener(v -> {
            Intent i = new Intent(this, QuizActivity.class);
            i.putExtra(EXTRA_CATEGORY_ID, categoryId);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (categoryId == -1) return;
        List<Word> words = db.getVocabulary(categoryId);
        adapter = new WordAdapter(this, words, null, this);
        ((ListView) findViewById(R.id.listView)).setAdapter(adapter);
    }

    @Override
    public void onSpeak(Word word) {
        speaker.speak(word.french);
    }

    @Override
    public void onFavoriteClicked(Word word) {
        if (word.favorite) {
            db.removeFavorite(word.id);
            Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show();
        } else {
            db.addFavorite(word.id);
            Toast.makeText(this, "Added to favorites ❤️", Toast.LENGTH_SHORT).show();
        }
        word.favorite = !word.favorite;
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        if (speaker != null) speaker.shutdown();
        super.onDestroy();
    }
}
