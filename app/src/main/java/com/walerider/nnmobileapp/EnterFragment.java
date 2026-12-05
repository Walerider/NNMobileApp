package com.walerider.nnmobileapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.walerider.nnmobileapp.data.AppDatabase;
import com.walerider.nnmobileapp.data.SessionManager;

/**
 * Login screen.
 */
public class EnterFragment extends Fragment {

    private EditText loginEditText;
    private EditText passwordEditText;
    private NavController navController;

    public EnterFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_enter, container, false);
        MainActivity activity = (MainActivity) requireActivity();
        AppDatabase database = activity.getDatabase();
        SessionManager session = activity.getSessionManager();

        NavHostFragment navHostFragment = (NavHostFragment) requireActivity()
                .getSupportFragmentManager().findFragmentById(R.id.fragmentContainerView);
        navController = navHostFragment.getNavController();

        loginEditText = view.findViewById(R.id.LoginEditText);
        passwordEditText = view.findViewById(R.id.PasswordEditText);

        view.<Button>findViewById(R.id.loginRedirect)
                .setOnClickListener(v -> navController.navigate(R.id.registrationFragment));

        view.<Button>findViewById(R.id.EnterButton).setOnClickListener(v -> {
            if (!areFieldsFilled()) {
                return;
            }
            String login = loginEditText.getText().toString();
            String fio = database.findUserForLogin(login,
                    passwordEditText.getText().toString());
            if (fio == null) {
                loginEditText.setError(getString(R.string.user_does_not_exist));
            } else if (TextUtils.isEmpty(fio)) {
                passwordEditText.setError(getString(R.string.wrong_password));
            } else {
                session.signIn(login, fio);
                navController.navigate(R.id.profileFragment);
            }
        });
        return view;
    }

    private boolean areFieldsFilled() {
        boolean valid = true;
        if (loginEditText.getText().length() == 0) {
            loginEditText.setError(getString(R.string.enter_login));
            valid = false;
        }
        if (passwordEditText.getText().length() == 0) {
            passwordEditText.setError(getString(R.string.enter_password));
            valid = false;
        }
        return valid;
    }
}
