package com.iau.frenchacademy;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;
import java.util.Map;

/** List adapter for vocabulary cards, used by the Vocabulary and Favorites screens. */
public class WordAdapter extends ArrayAdapter<Word> {

    public interface Listener {
        void onSpeak(Word word);
        void onFavoriteClicked(Word word);
    }

    private final Listener listener;
    private final Map<Integer, String> categoryNames; // optional, shown under the word

    public WordAdapter(Context context, List<Word> words, Map<Integer, String> categoryNames, Listener listener) {
        super(context, 0, words);
        this.listener = listener;
        this.categoryNames = categoryNames;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        View v = convertView != null ? convertView
                : LayoutInflater.from(getContext()).inflate(R.layout.item_word, parent, false);
        Word w = getItem(position);
        if (w == null) return v;

        ((TextView) v.findViewById(R.id.tvFrench)).setText(w.french);
        ((TextView) v.findViewById(R.id.tvEnglish)).setText(w.english);

        TextView extra = v.findViewById(R.id.tvExtra);
        if (categoryNames != null && categoryNames.containsKey(w.categoryId)) {
            extra.setVisibility(View.VISIBLE);
            extra.setText(categoryNames.get(w.categoryId));
        } else {
            extra.setVisibility(View.GONE);
        }

        ImageButton fav = v.findViewById(R.id.btnFavorite);
        fav.setImageResource(w.favorite ? R.drawable.ic_heart : R.drawable.ic_heart_outline);
        fav.setOnClickListener(b -> listener.onFavoriteClicked(w));
        v.findViewById(R.id.btnSpeak).setOnClickListener(b -> listener.onSpeak(w));
        v.setOnClickListener(b -> listener.onSpeak(w)); // tapping the card also plays the word
        return v;
    }
}
