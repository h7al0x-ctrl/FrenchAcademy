package com.iau.frenchacademy;

import android.content.Context;
import android.content.Intent;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;

import java.util.Locale;

/** Small wrapper around Android's Text-to-Speech engine, set to French. */
public class FrenchSpeaker implements TextToSpeech.OnInitListener {

    private final Context context;
    private final TextToSpeech tts;
    private boolean ready = false;
    private boolean missingLanguage = false;

    public FrenchSpeaker(Context context) {
        this.context = context;
        this.tts = new TextToSpeech(context, this);
    }

    @Override
    public void onInit(int status) {
        if (status != TextToSpeech.SUCCESS) return;
        int result = tts.setLanguage(Locale.FRENCH);
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            missingLanguage = true;
        } else {
            tts.setSpeechRate(0.85f); // a little slower for beginners
            ready = true;
        }
    }

    public void speak(String text) {
        if (ready) {
            // Remove ellipses/question marks so the engine reads the word naturally.
            String clean = text.replace("…", "").replace("?", "").trim();
            tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "word");
        } else if (missingLanguage) {
            Toast.makeText(context, "French voice data is not installed. Please install it.",
                    Toast.LENGTH_LONG).show();
            try {
                Intent install = new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA);
                install.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(install);
            } catch (Exception ignored) {
                // No TTS installer on this device.
            }
        } else {
            Toast.makeText(context, "Pronunciation is loading, try again in a moment.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    public void shutdown() {
        tts.stop();
        tts.shutdown();
    }
}
