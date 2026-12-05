package com.walerider.nnmobileapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.walerider.nnmobileapp.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Central access point to the application SQLite database.
 *
 * <p>All SQL statements live here so that fragments and activities never
 * concatenate user input into raw queries (which was a SQL-injection risk in
 * the previous version of this code).</p>
 */
public class AppDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "app.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_POSITIONS = "positions";
    public static final String TABLE_USERS_FAVORITES = "users_favorites";

    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
                    "login TEXT PRIMARY KEY, " +
                    "fio TEXT, " +
                    "password TEXT)";

    private static final String CREATE_TABLE_POSITIONS =
            "CREATE TABLE IF NOT EXISTS " + TABLE_POSITIONS + " (" +
                    "title TEXT PRIMARY KEY, " +
                    "coordinates TEXT, " +
                    "address TEXT, " +
                    "photo INTEGER)";

    private static final String CREATE_TABLE_USERS_FAVORITES =
            "CREATE TABLE IF NOT EXISTS " + TABLE_USERS_FAVORITES + " (" +
                    "user_login TEXT, " +
                    "favorite_title TEXT, " +
                    "PRIMARY KEY (user_login, favorite_title), " +
                    "FOREIGN KEY (user_login) REFERENCES " + TABLE_USERS + "(login), " +
                    "FOREIGN KEY (favorite_title) REFERENCES " + TABLE_POSITIONS + "(title))";

    /** Seed positions inserted on first launch: title, coordinates, address, photo resource. */
    private static final Object[][] SEED_POSITIONS = {
            {"Собор Александра Невского", "56.844068,53.200970",
                    "улица Максима Горького, 66", R.drawable.sobor},
            {"Кафедральный собор Архангела Михаила", "56.849569,53.205296",
                    "улица Карла Маркса, 222", R.drawable.caf_sobor_archangela},
            {"Государственный зоологический парк Удмуртии", "56.865361,53.174488",
                    "улица Кирова, 8", R.drawable.zoo},
            {"Ижевский государственный технический университет имени М. Т. Калашникова",
                    "56.871179,53.174995", "Студенческая улица, 7", R.drawable.istu},
    };

    /** Demo account seeded so the app has some pre-filled favorites on first run. */
    private static final String DEMO_LOGIN = "Walerider";
    private static final String DEMO_FIO = "Нелюбин Ярослав Садаевич";
    private static final String DEMO_PASSWORD = "Password";

    private static volatile AppDatabase instance;

    private AppDatabase(@NonNull Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = new AppDatabase(context);
                }
            }
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_POSITIONS);
        db.execSQL(CREATE_TABLE_USERS_FAVORITES);
        seedData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Tables are created with CREATE TABLE IF NOT EXISTS, so an existing
        // database only needs the seed data re-checked.
        seedData(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys = ON");
        }
    }

    private void seedData(SQLiteDatabase db) {
        for (Object[] position : SEED_POSITIONS) {
            ContentValues values = new ContentValues();
            values.put("title", (String) position[0]);
            values.put("coordinates", (String) position[1]);
            values.put("address", (String) position[2]);
            values.put("photo", (Integer) position[3]);
            db.insertWithOnConflict(TABLE_POSITIONS, null, values,
                    SQLiteDatabase.CONFLICT_IGNORE);
        }

        if (!userExists(db, DEMO_LOGIN)) {
            ContentValues values = new ContentValues();
            values.put("login", DEMO_LOGIN);
            values.put("fio", DEMO_FIO);
            values.put("password", DEMO_PASSWORD);
            db.insertWithOnConflict(TABLE_USERS, null, values,
                    SQLiteDatabase.CONFLICT_IGNORE);

            addFavorite(db, DEMO_LOGIN, "Собор Александра Невского");
            addFavorite(db, DEMO_LOGIN,
                    "Ижевский государственный технический университет имени М. Т. Калашникова");
        }
    }

    private static boolean userExists(SQLiteDatabase db, String login) {
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{"login"},
                "login = ?", new String[]{login}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    /**
     * Returns the login of the user with the given full name (FIO), or
     * {@code null} if no such user exists.
     */
    @Nullable
    public String getLoginByFio(String fio) {
        try (Cursor cursor = getReadableDatabase().query(TABLE_USERS,
                new String[]{"login"}, "fio = ?", new String[]{fio},
                null, null, null)) {
            return cursor.moveToFirst() ? cursor.getString(0) : null;
        }
    }

    /**
     * Validates credentials.
     *
     * @return the stored FIO when login and password match, {@code null} when
     *         the login does not exist and {@code ""} when the password is
     *         wrong.
     */
    @Nullable
    public String findUserForLogin(String login, String password) {
        try (Cursor cursor = getReadableDatabase().query(TABLE_USERS,
                new String[]{"login", "fio", "password"},
                "login = ?", new String[]{login}, null, null, null)) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            if (!cursor.getString(2).equals(password)) {
                return "";
            }
            return cursor.getString(1);
        }
    }

    @Nullable
    public String getUserFio(String login) {
        try (Cursor cursor = getReadableDatabase().query(TABLE_USERS,
                new String[]{"fio"}, "login = ?", new String[]{login},
                null, null, null)) {
            return cursor.moveToFirst() ? cursor.getString(0) : null;
        }
    }

    public boolean isLoginTaken(String login) {
        return userExists(getReadableDatabase(), login);
    }

    public void insertUser(String login, String fio, String password) {
        ContentValues values = new ContentValues();
        values.put("login", login);
        values.put("fio", fio);
        values.put("password", password);
        getWritableDatabase().insertWithOnConflict(TABLE_USERS, null, values,
                SQLiteDatabase.CONFLICT_IGNORE);
    }

    /** All positions stored in the database. */
    @NonNull
    public List<Position> getAllPositions() {
        List<Position> positions = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(TABLE_POSITIONS,
                null, null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                positions.add(readPosition(cursor));
            }
        }
        return positions;
    }

    /** Favorites of the given user, resolved against the positions table. */
    @NonNull
    public List<Position> getFavorites(String login) {
        List<Position> favorites = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT p.* FROM " + TABLE_POSITIONS + " p " +
                        "INNER JOIN " + TABLE_USERS_FAVORITES + " uf " +
                        "ON uf.favorite_title = p.title " +
                        "WHERE uf.user_login = ?", new String[]{login})) {
            while (cursor.moveToNext()) {
                favorites.add(readPosition(cursor));
            }
        }
        return favorites;
    }

    public boolean isFavorite(String login, String title) {
        try (Cursor cursor = getReadableDatabase().query(TABLE_USERS_FAVORITES,
                new String[]{"favorite_title"},
                "user_login = ? AND favorite_title = ?",
                new String[]{login, title}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    public void addFavorite(String login, String title) {
        addFavorite(getWritableDatabase(), login, title);
    }

    private static void addFavorite(SQLiteDatabase db, String login, String title) {
        ContentValues values = new ContentValues();
        values.put("user_login", login);
        values.put("favorite_title", title);
        db.insertWithOnConflict(TABLE_USERS_FAVORITES, null, values,
                SQLiteDatabase.CONFLICT_IGNORE);
    }

    private static Position readPosition(Cursor cursor) {
        return new Position(
                cursor.getString(cursor.getColumnIndexOrThrow("title")),
                cursor.getString(cursor.getColumnIndexOrThrow("coordinates")),
                cursor.getString(cursor.getColumnIndexOrThrow("address")),
                cursor.getInt(cursor.getColumnIndexOrThrow("photo")));
    }
}
