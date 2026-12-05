package com.walerider.nnmobileapp.util;

import android.content.Context;
import android.content.SharedPreferences;

public final class SessionStore {

    public static final String PREFS_NAME = "session";
    public static final String KEY_FIO = "user_fio";

    private SessionStore() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String read(Context context) {
        return prefs(context).getString(KEY_FIO, null);
    }

    public static void write(Context context, String data) {
        prefs(context).edit().putString(KEY_FIO, data).apply();
    }

    public static void clear(Context context) {
        prefs(context).edit().remove(KEY_FIO).apply();
    }
}
