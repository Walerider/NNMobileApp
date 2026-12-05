package com.walerider.nnmobileapp.data;

import android.content.Context;

import androidx.annotation.Nullable;

import com.walerider.nnmobileapp.util.SessionStore;

/**
 * Keeps track of the currently logged-in user. Replaces the scattered,
 * duplicated login state that used to live in MainActivity and every fragment.
 */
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

    /** Reads the persisted session file (if any) and resolves the login. */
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
            // The saved name no longer matches any user: treat as logged out.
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

    /** Full name (FIO) of the current user, or {@code null} when logged out. */
    @Nullable
    public String getFullName() {
        return loggedIn ? database.getUserFio(login) : null;
    }
}
