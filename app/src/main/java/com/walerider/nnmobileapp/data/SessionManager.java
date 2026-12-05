package com.walerider.nnmobileapp.data;

import android.content.Context;

import androidx.annotation.Nullable;

import com.walerider.nnmobileapp.util.SessionStore;

public class SessionManager {

    private final Context context;
    private final AppDatabase database;

    @Nullable
    private String login;
    private boolean loggedIn;

    public SessionManager(Context context) {
        this.context = context.getApplicationContext();
        this.database = AppDatabase.getInstance(this.context);
        restore();
    }

    public void restore() {
        String fio = SessionStore.read(context);
        if (fio == null) {
            loggedIn = false;
            login = null;
            return;
        }
        loggedIn = true;
        String resolvedLogin = database.getLoginByFio(fio);
        if (resolvedLogin != null) {
            login = resolvedLogin;
        } else {
            loggedIn = false;
        }
    }

    public void signIn(String login, String fio) {
        this.login = login;
        this.loggedIn = true;
        SessionStore.write(context, fio);
    }

    public void signOut() {
        login = null;
        loggedIn = false;
        SessionStore.clear(context);
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    @Nullable
    public String getLogin() {
        return login;
    }

    @Nullable
    public String getFullName() {
        return loggedIn ? database.getUserFio(login) : null;
    }
}
