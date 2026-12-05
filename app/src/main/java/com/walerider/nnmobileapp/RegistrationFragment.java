package com.walerider.nnmobileapp;

import android.os.Bundle;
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
 * Registration screen.
 */
public class RegistrationFragment extends Fragment {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private EditText fullNameEditText;
    private EditText loginEditText;
    private EditText passwordEditText;
    private EditText repeatPasswordEditText;
    private NavController navController;

    public RegistrationFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_registration, container, false);
        MainActivity activity = (MainActivity) requireActivity();
        AppDatabase database = activity.getDatabase();
        SessionManager session = activity.getSessionManager();

        NavHostFragment navHostFragment = (NavHostFragment) requireActivity()
                .getSupportFragmentManager().findFragmentById(R.id.fragmentContainerView);
        navController = navHostFragment.getNavController();

        fullNameEditText = view.findViewById(R.id.FullNameEditText);
        loginEditText = view.findViewById(R.id.RegLoginEditText);
        passwordEditText = view.findViewById(R.id.RegPasswordEditText);
        repeatPasswordEditText = view.findViewById(R.id.RepeatPasswordEditText);

        view.<Button>findViewById(R.id.registerRedirect)
                .setOnClickListener(v -> navController.navigate(R.id.enterFragment));

        view.<Button>findViewById(R.id.RegButton).setOnClickListener(v -> {
            if (!areFieldsValid()) {
                return;
            }
            String login = loginEditText.getText().toString();
            if (database.isLoginTaken(login)) {
                loginEditText.setError(getString(R.string.login_already_exists));
                return;
            }
            String fio = fullNameEditText.getText().toString();
            String password = passwordEditText.getText().toString();
            database.insertUser(login, fio, password);
            session.signIn(login, fio);
            navController.navigate(R.id.profileFragment);
        });
        return view;
    }

    /**
     * Validates every field in a single pass — replaces the previous method
     * that enumerated all possible empty-field combinations by hand.
     */
    private boolean areFieldsValid() {
        boolean valid = true;
        if (fullNameEditText.length() == 0) {
            fullNameEditText.setError(getString(R.string.enter_full_name));
            valid = false;
        }
        if (loginEditText.length() == 0) {
            loginEditText.setError(getString(R.string.enter_login));
            valid = false;
        }
        if (passwordEditText.length() == 0) {
            passwordEditText.setError(getString(R.string.enter_password));
            valid = false;
        } else if (passwordEditText.length() < MIN_PASSWORD_LENGTH) {
            passwordEditText.setError(getString(R.string.password_too_short));
            valid = false;
        }
        if (repeatPasswordEditText.length() == 0) {
            repeatPasswordEditText.setError(getString(R.string.repeat_password));
            valid = false;
        }
        if (valid && !passwordEditText.getText().toString()
                .equals(repeatPasswordEditText.getText().toString())) {
            passwordEditText.setError(getString(R.string.passwords_do_not_match));
            repeatPasswordEditText.setError(getString(R.string.passwords_do_not_match));
            valid = false;
        }
        return valid;
    }
}
