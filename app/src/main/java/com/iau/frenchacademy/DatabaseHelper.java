package com.iau.frenchacademy;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Manages the local SQLite database: creates the 7 tables, fills them with the
 * lesson content and offers all read/write operations used by the activities.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "french_academy.db";
    private static final int DB_VERSION = 1;

    /** The app has a single local user. */
    public static final int USER_ID = 1;

    /** A quiz score of at least this percentage marks a lesson as completed. */
    public static final int PASS_PERCENT = 60;

    // Table names
    public static final String T_USERS = "Users";
    public static final String T_CATEGORIES = "Categories";
    public static final String T_VOCABULARY = "Vocabulary";
    public static final String T_QUESTIONS = "Questions";
    public static final String T_QUIZ_RESULTS = "QuizResults";
    public static final String T_FAVORITES = "Favorites";
    public static final String T_PROGRESS = "Progress";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_USERS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "email TEXT, "
                + "join_date TEXT)");

        db.execSQL("CREATE TABLE " + T_CATEGORIES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "description TEXT, "
                + "icon TEXT)");

        db.execSQL("CREATE TABLE " + T_VOCABULARY + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "category_id INTEGER NOT NULL REFERENCES " + T_CATEGORIES + "(id), "
                + "french TEXT NOT NULL, "
                + "english TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + T_QUESTIONS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "category_id INTEGER NOT NULL REFERENCES " + T_CATEGORIES + "(id), "
                + "question TEXT NOT NULL, "
                + "option_a TEXT, option_b TEXT, option_c TEXT, option_d TEXT, "
                + "correct_answer TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + T_QUIZ_RESULTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL REFERENCES " + T_USERS + "(id), "
                + "category_id INTEGER NOT NULL REFERENCES " + T_CATEGORIES + "(id), "
                + "score INTEGER NOT NULL, "
                + "total INTEGER NOT NULL, "
                + "date TEXT)");

        db.execSQL("CREATE TABLE " + T_FAVORITES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL REFERENCES " + T_USERS + "(id), "
                + "vocab_id INTEGER NOT NULL REFERENCES " + T_VOCABULARY + "(id), "
                + "UNIQUE(user_id, vocab_id))");

        db.execSQL("CREATE TABLE " + T_PROGRESS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL REFERENCES " + T_USERS + "(id), "
                + "category_id INTEGER NOT NULL REFERENCES " + T_CATEGORIES + "(id), "
                + "completed INTEGER NOT NULL DEFAULT 0, "
                + "best_score INTEGER NOT NULL DEFAULT -1, "
                + "last_studied TEXT, "
                + "UNIQUE(user_id, category_id))");

        seedData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_PROGRESS);
        db.execSQL("DROP TABLE IF EXISTS " + T_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + T_QUIZ_RESULTS);
        db.execSQL("DROP TABLE IF EXISTS " + T_QUESTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + T_VOCABULARY);
        db.execSQL("DROP TABLE IF EXISTS " + T_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + T_USERS);
        onCreate(db);
    }

    // ------------------------------------------------------------------
    // Initial content
    // ------------------------------------------------------------------

    private static final String[][] CATEGORY_INFO = {
            {"Greetings", "Say hello and goodbye", "👋"},
            {"Numbers", "Count from one to ten", "🔢"},
            {"Food", "Everyday food and drinks", "🥐"},
            {"Family", "Talk about your family", "👨‍👩‍👧"},
            {"Colors", "Describe the world in color", "🎨"},
            {"Everyday Expressions", "Useful phrases for daily life", "💬"},
            {"Travel", "Get around in a French city", "✈️"},
    };

    /** Each row is {french, english}; index matches CATEGORY_INFO. */
    private static final String[][][] WORDS = {
            { // Greetings
                    {"Bonjour", "Hello / Good morning"},
                    {"Bonsoir", "Good evening"},
                    {"Salut", "Hi"},
                    {"Au revoir", "Goodbye"},
                    {"Merci", "Thank you"},
                    {"S'il vous plaît", "Please"},
                    {"Comment ça va ?", "How are you?"},
                    {"Bonne nuit", "Good night"},
            },
            { // Numbers
                    {"Un", "One"},
                    {"Deux", "Two"},
                    {"Trois", "Three"},
                    {"Quatre", "Four"},
                    {"Cinq", "Five"},
                    {"Six", "Six"},
                    {"Sept", "Seven"},
                    {"Huit", "Eight"},
                    {"Neuf", "Nine"},
                    {"Dix", "Ten"},
            },
            { // Food
                    {"Le pain", "Bread"},
                    {"Le fromage", "Cheese"},
                    {"L'eau", "Water"},
                    {"Le lait", "Milk"},
                    {"La pomme", "Apple"},
                    {"Le poulet", "Chicken"},
                    {"Le riz", "Rice"},
                    {"Le café", "Coffee"},
            },
            { // Family
                    {"La mère", "Mother"},
                    {"Le père", "Father"},
                    {"Le frère", "Brother"},
                    {"La sœur", "Sister"},
                    {"Le fils", "Son"},
                    {"La fille", "Daughter"},
                    {"Le grand-père", "Grandfather"},
                    {"La grand-mère", "Grandmother"},
            },
            { // Colors
                    {"Rouge", "Red"},
                    {"Bleu", "Blue"},
                    {"Vert", "Green"},
                    {"Jaune", "Yellow"},
                    {"Noir", "Black"},
                    {"Blanc", "White"},
                    {"Orange", "Orange"},
                    {"Rose", "Pink"},
            },
            { // Everyday expressions
                    {"Oui", "Yes"},
                    {"Non", "No"},
                    {"Excusez-moi", "Excuse me"},
                    {"Je ne comprends pas", "I don't understand"},
                    {"Je m'appelle…", "My name is…"},
                    {"Enchanté", "Nice to meet you"},
                    {"De rien", "You're welcome"},
                    {"Pardon", "Sorry"},
            },
            { // Travel
                    {"L'aéroport", "Airport"},
                    {"La gare", "Train station"},
                    {"L'hôtel", "Hotel"},
                    {"Le billet", "Ticket"},
                    {"La valise", "Suitcase"},
                    {"Le passeport", "Passport"},
                    {"La plage", "Beach"},
                    {"Où est… ?", "Where is…?"},
            },
    };

    private void seedData(SQLiteDatabase db) {
        ContentValues user = new ContentValues();
        user.put("id", USER_ID);
        user.put("name", "Learner");
        user.put("email", "");
        user.put("join_date", today());
        db.insert(T_USERS, null, user);

        Random random = new Random(526); // fixed seed → same questions on every install

        for (int c = 0; c < CATEGORY_INFO.length; c++) {
            ContentValues cat = new ContentValues();
            cat.put("name", CATEGORY_INFO[c][0]);
            cat.put("description", CATEGORY_INFO[c][1]);
            cat.put("icon", CATEGORY_INFO[c][2]);
            long categoryId = db.insert(T_CATEGORIES, null, cat);

            String[][] words = WORDS[c];
            for (String[] w : words) {
                ContentValues v = new ContentValues();
                v.put("category_id", categoryId);
                v.put("french", w[0]);
                v.put("english", w[1]);
                db.insert(T_VOCABULARY, null, v);
            }

            // One multiple-choice question per word, alternating direction.
            for (int i = 0; i < words.length; i++) {
                boolean frenchToEnglish = (i % 2 == 0);
                int answerSide = frenchToEnglish ? 1 : 0;
                String questionText = frenchToEnglish
                        ? "What does \"" + words[i][0] + "\" mean?"
                        : "How do you say \"" + words[i][1] + "\" in French?";

                List<Integer> others = new ArrayList<>();
                for (int j = 0; j < words.length; j++) if (j != i) others.add(j);
                Collections.shuffle(others, random);

                List<String> options = new ArrayList<>();
                options.add(words[i][answerSide]);
                for (int k = 0; k < 3; k++) options.add(words[others.get(k)][answerSide]);
                Collections.shuffle(options, random);

                ContentValues q = new ContentValues();
                q.put("category_id", categoryId);
                q.put("question", questionText);
                q.put("option_a", options.get(0));
                q.put("option_b", options.get(1));
                q.put("option_c", options.get(2));
                q.put("option_d", options.get(3));
                q.put("correct_answer", words[i][answerSide]);
                db.insert(T_QUESTIONS, null, q);
            }
        }
    }

    private static String today() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
    }

    // ------------------------------------------------------------------
    // Categories / lessons
    // ------------------------------------------------------------------

    private static final String CATEGORY_QUERY =
            "SELECT c.id, c.name, c.description, c.icon, "
                    + "(SELECT COUNT(*) FROM " + T_VOCABULARY + " v WHERE v.category_id = c.id) AS word_count, "
                    + "IFNULL(p.completed, 0) AS completed, "
                    + "IFNULL(p.best_score, -1) AS best_score "
                    + "FROM " + T_CATEGORIES + " c "
                    + "LEFT JOIN " + T_PROGRESS + " p ON p.category_id = c.id AND p.user_id = " + USER_ID;

    public List<Category> getCategories() {
        List<Category> list = new ArrayList<>();
        try (Cursor cur = getReadableDatabase().rawQuery(CATEGORY_QUERY + " ORDER BY c.id", null)) {
            while (cur.moveToNext()) list.add(readCategory(cur));
        }
        return list;
    }

    public Category getCategory(int categoryId) {
        try (Cursor cur = getReadableDatabase().rawQuery(CATEGORY_QUERY + " WHERE c.id = ?",
                new String[]{String.valueOf(categoryId)})) {
            return cur.moveToFirst() ? readCategory(cur) : null;
        }
    }

    private Category readCategory(Cursor cur) {
        Category c = new Category();
        c.id = cur.getInt(0);
        c.name = cur.getString(1);
        c.description = cur.getString(2);
        c.icon = cur.getString(3);
        c.wordCount = cur.getInt(4);
        c.completed = cur.getInt(5) == 1;
        c.bestScore = cur.getInt(6);
        return c;
    }

    public int getCategoryCount() {
        return count("SELECT COUNT(*) FROM " + T_CATEGORIES);
    }

    // ------------------------------------------------------------------
    // Vocabulary & favorites
    // ------------------------------------------------------------------

    public List<Word> getVocabulary(int categoryId) {
        String sql = "SELECT v.id, v.category_id, v.french, v.english, "
                + "CASE WHEN f.id IS NULL THEN 0 ELSE 1 END "
                + "FROM " + T_VOCABULARY + " v "
                + "LEFT JOIN " + T_FAVORITES + " f ON f.vocab_id = v.id AND f.user_id = " + USER_ID
                + " WHERE v.category_id = ? ORDER BY v.id";
        return readWords(sql, new String[]{String.valueOf(categoryId)});
    }

    public List<Word> getFavorites() {
        String sql = "SELECT v.id, v.category_id, v.french, v.english, 1 "
                + "FROM " + T_FAVORITES + " f JOIN " + T_VOCABULARY + " v ON v.id = f.vocab_id "
                + "WHERE f.user_id = " + USER_ID + " ORDER BY f.id DESC";
        return readWords(sql, null);
    }

    private List<Word> readWords(String sql, String[] args) {
        List<Word> list = new ArrayList<>();
        try (Cursor cur = getReadableDatabase().rawQuery(sql, args)) {
            while (cur.moveToNext()) {
                Word w = new Word();
                w.id = cur.getInt(0);
                w.categoryId = cur.getInt(1);
                w.french = cur.getString(2);
                w.english = cur.getString(3);
                w.favorite = cur.getInt(4) == 1;
                list.add(w);
            }
        }
        return list;
    }

    public void addFavorite(int vocabId) {
        ContentValues cv = new ContentValues();
        cv.put("user_id", USER_ID);
        cv.put("vocab_id", vocabId);
        getWritableDatabase().insertWithOnConflict(T_FAVORITES, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public void removeFavorite(int vocabId) {
        getWritableDatabase().delete(T_FAVORITES, "user_id = ? AND vocab_id = ?",
                new String[]{String.valueOf(USER_ID), String.valueOf(vocabId)});
    }

    public int getFavoriteCount() {
        return count("SELECT COUNT(*) FROM " + T_FAVORITES + " WHERE user_id = " + USER_ID);
    }

    // ------------------------------------------------------------------
    // Quiz
    // ------------------------------------------------------------------

    public List<Question> getQuestions(int categoryId) {
        List<Question> list = new ArrayList<>();
        try (Cursor cur = getReadableDatabase().rawQuery(
                "SELECT id, category_id, question, option_a, option_b, option_c, option_d, correct_answer "
                        + "FROM " + T_QUESTIONS + " WHERE category_id = ?",
                new String[]{String.valueOf(categoryId)})) {
            while (cur.moveToNext()) {
                Question q = new Question();
                q.id = cur.getInt(0);
                q.categoryId = cur.getInt(1);
                q.text = cur.getString(2);
                for (int i = 0; i < 4; i++) q.options[i] = cur.getString(3 + i);
                q.correctAnswer = cur.getString(7);
                list.add(q);
            }
        }
        return list;
    }

    /** Saves a quiz attempt and updates the lesson's progress (best score / completed). */
    public void saveQuizResult(int categoryId, int score, int total) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues r = new ContentValues();
            r.put("user_id", USER_ID);
            r.put("category_id", categoryId);
            r.put("score", score);
            r.put("total", total);
            r.put("date", today());
            db.insert(T_QUIZ_RESULTS, null, r);

            int percent = total == 0 ? 0 : Math.round(score * 100f / total);
            ensureProgressRow(db, categoryId);
            db.execSQL("UPDATE " + T_PROGRESS + " SET "
                            + "best_score = MAX(best_score, ?), "
                            + "completed = CASE WHEN completed = 1 OR ? >= " + PASS_PERCENT + " THEN 1 ELSE 0 END, "
                            + "last_studied = ? "
                            + "WHERE user_id = ? AND category_id = ?",
                    new Object[]{percent, percent, today(), USER_ID, categoryId});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Records that the user opened a lesson. */
    public void markLessonStudied(int categoryId) {
        SQLiteDatabase db = getWritableDatabase();
        ensureProgressRow(db, categoryId);
        ContentValues cv = new ContentValues();
        cv.put("last_studied", today());
        db.update(T_PROGRESS, cv, "user_id = ? AND category_id = ?",
                new String[]{String.valueOf(USER_ID), String.valueOf(categoryId)});
    }

    private void ensureProgressRow(SQLiteDatabase db, int categoryId) {
        ContentValues p = new ContentValues();
        p.put("user_id", USER_ID);
        p.put("category_id", categoryId);
        db.insertWithOnConflict(T_PROGRESS, null, p, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public List<QuizResult> getRecentResults(int limit) {
        List<QuizResult> list = new ArrayList<>();
        try (Cursor cur = getReadableDatabase().rawQuery(
                "SELECT c.name, r.score, r.total, r.date FROM " + T_QUIZ_RESULTS + " r "
                        + "JOIN " + T_CATEGORIES + " c ON c.id = r.category_id "
                        + "WHERE r.user_id = " + USER_ID + " ORDER BY r.id DESC LIMIT " + limit, null)) {
            while (cur.moveToNext()) {
                QuizResult r = new QuizResult();
                r.categoryName = cur.getString(0);
                r.score = cur.getInt(1);
                r.total = cur.getInt(2);
                r.date = cur.getString(3);
                list.add(r);
            }
        }
        return list;
    }

    // ------------------------------------------------------------------
    // Statistics
    // ------------------------------------------------------------------

    public int getCompletedCount() {
        return count("SELECT COUNT(*) FROM " + T_PROGRESS
                + " WHERE completed = 1 AND user_id = " + USER_ID);
    }

    public int getQuizCount() {
        return count("SELECT COUNT(*) FROM " + T_QUIZ_RESULTS + " WHERE user_id = " + USER_ID);
    }

    /** Average quiz percentage, or -1 if no quiz was taken. */
    public int getAverageScore() {
        try (Cursor cur = getReadableDatabase().rawQuery(
                "SELECT AVG(score * 100.0 / total) FROM " + T_QUIZ_RESULTS
                        + " WHERE total > 0 AND user_id = " + USER_ID, null)) {
            if (cur.moveToFirst() && !cur.isNull(0)) return Math.round(cur.getFloat(0));
        }
        return -1;
    }

    private int count(String sql) {
        try (Cursor cur = getReadableDatabase().rawQuery(sql, null)) {
            return cur.moveToFirst() ? cur.getInt(0) : 0;
        }
    }

    // ------------------------------------------------------------------
    // User profile
    // ------------------------------------------------------------------

    public User getUser() {
        try (Cursor cur = getReadableDatabase().rawQuery(
                "SELECT id, name, email, join_date FROM " + T_USERS + " WHERE id = " + USER_ID, null)) {
            if (cur.moveToFirst()) {
                User u = new User();
                u.id = cur.getInt(0);
                u.name = cur.getString(1);
                u.email = cur.getString(2);
                u.joinDate = cur.getString(3);
                return u;
            }
        }
        return null;
    }

    public void updateUser(String name, String email) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("email", email);
        getWritableDatabase().update(T_USERS, cv, "id = ?", new String[]{String.valueOf(USER_ID)});
    }
}
