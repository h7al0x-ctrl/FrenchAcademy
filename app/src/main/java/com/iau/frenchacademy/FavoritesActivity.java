package com.iau.frenchacademy;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Lists all saved words; tap ❤ to remove a word, 🔊 to hear it. */
public class FavoritesActivity extends AppCompatActivity implements WordAdapter.Listener {

    private DatabaseHelper db;
    private FrenchSpeaker speaker;
    private WordAdapter adapter;
    private List<Word> favorites;
    private TextView tvHeader, tvEmpty;
    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        setTitle(R.string.favorites);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = DatabaseHelper.getInstance(this);
        speaker = new FrenchSpeaker(this);
        tvHeader = findViewById(R.id.tvHeader);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvEmpty.setText(R.string.no_favorites);
        listView = findViewById(R.id.listView);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Map<Integer, String> categoryNames = new HashMap<>();
        for (Category c : db.getCategories()) categoryNames.put(c.id, c.icon + " " + c.name);

        favorites = db.getFavorites();
        adapter = new WordAdapter(this, favorites, categoryNames, this);
        listView.setAdapter(adapter);
        updateEmptyState();
    }

    private void updateEmptyState() {
        boolean empty = favorites.isEmpty();
        listView.setVisibility(empty ? View.GONE : View.VISIBLE);
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        tvHeader.setText(empty ? "" : favorites.size() + " saved word" + (favorites.size() == 1 ? "" : "s")
                + " — tap ❤ to remove");
    }

    @Override
    public void onSpeak(Word word) {
        speaker.speak(word.french);
    }

    @Override
    public void onFavoriteClicked(Word word) {
        db.removeFavorite(word.id);
        favorites.remove(word);
        adapter.notifyDataSetChanged();
        updateEmptyState();
        Toast.makeText(this, "\"" + word.french + "\" removed", Toast.LENGTH_SHORT).show();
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
