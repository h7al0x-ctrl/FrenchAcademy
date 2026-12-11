package com.iau.frenchacademy;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Shows and edits the user's profile, learning statistics and reminder settings. */
public class ProfileActivity extends AppCompatActivity {

    private static final String PREFS = "settings";
    private static final String KEY_REMINDER = "daily_reminder";

    private DatabaseHelper db;
    private TextInputEditText etName, etEmail;
    private TextInputLayout tilEmail;
    private TextView tvAvatar;
    private SwitchMaterial switchReminder;
    private SharedPreferences prefs;

    /** What to do after the notification permission dialog: true = enable daily, false = send now. */
    private boolean pendingDailyEnable;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    if (pendingDailyEnable) enableDailyReminder();
                    else sendReminderNow();
                } else {
                    switchReminder.setChecked(false);
                    Toast.makeText(this, "Notifications are needed for reminders.", Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        setTitle(R.string.profile);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = DatabaseHelper.getInstance(this);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        tilEmail = findViewById(R.id.tilEmail);
        tvAvatar = findViewById(R.id.tvAvatar);
        switchReminder = findViewById(R.id.switchReminder);

        User user = db.getUser();
        if (user != null) {
            etName.setText(user.name);
            etEmail.setText(user.email);
            ((TextView) findViewById(R.id.tvJoined)).setText("Learning since " + user.joinDate.substring(0, 10));
            updateAvatar(user.name);
        }

        findViewById(R.id.btnSave).setOnClickListener(v -> saveProfile());

        switchReminder.setChecked(prefs.getBoolean(KEY_REMINDER, false));
        switchReminder.setOnCheckedChangeListener((button, checked) -> {
            if (!button.isPressed()) return; // ignore programmatic changes
            if (checked) {
                pendingDailyEnable = true;
                if (needsPermission()) requestPermission();
                else enableDailyReminder();
            } else {
                ReminderReceiver.cancel(this);
                prefs.edit().putBoolean(KEY_REMINDER, false).apply();
                Toast.makeText(this, "Daily reminder turned off", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnRemindNow).setOnClickListener(v -> {
            pendingDailyEnable = false;
            if (needsPermission()) requestPermission();
            else sendReminderNow();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        int avg = db.getAverageScore();
        String stats = "📚  Lessons completed: " + db.getCompletedCount() + " / " + db.getCategoryCount()
                + "\n📝  Quizzes taken: " + db.getQuizCount()
                + "\n🎯  Average score: " + (avg < 0 ? "—" : avg + "%")
                + "\n❤️  Favorite words: " + db.getFavoriteCount();
        ((TextView) findViewById(R.id.tvStats)).setText(stats);
    }

    private void saveProfile() {
        String name = etName.getText() == null ? "" : etName.getText().toString().trim();
        String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Please enter your name");
            return;
        }
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Please enter a valid email");
            return;
        }
        tilEmail.setError(null);
        db.updateUser(name, email);
        updateAvatar(name);
        Toast.makeText(this, "Profile saved ✔", Toast.LENGTH_SHORT).show();
    }

    private void updateAvatar(String name) {
        tvAvatar.setText(name == null || name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
    }

    private boolean needsPermission() {
        return !ReminderService.canNotify(this);
    }

    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void enableDailyReminder() {
        ReminderReceiver.scheduleDaily(this);
        prefs.edit().putBoolean(KEY_REMINDER, true).apply();
        switchReminder.setChecked(true);
        Toast.makeText(this, "You'll get a reminder every day at 6 PM", Toast.LENGTH_SHORT).show();
    }

    private void sendReminderNow() {
        startService(new Intent(this, ReminderService.class));
        Toast.makeText(this, "Reminder sent — check your notifications", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
