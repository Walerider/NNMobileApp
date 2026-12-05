package com.walerider.nnmobileapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.walerider.nnmobileapp.data.SessionManager;

/**
 * Profile screen: shows the logged-in user's full name and allows signing out.
 */
public class ProfileFragment extends Fragment {

    private NavController navController;

    public ProfileFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        NavHostFragment navHostFragment = (NavHostFragment) requireActivity()
                .getSupportFragmentManager().findFragmentById(R.id.fragmentContainerView);
        navController = navHostFragment.getNavController();

        if (!isLoggedIn()) {
            navController.navigate(R.id.registrationFragment);
        }

        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        SessionManager session = ((MainActivity) requireActivity()).getSessionManager();

        TextView profileName = view.findViewById(R.id.profile_name);
        String fullName = session.getFullName();
        profileName.setText(fullName != null ? fullName : "");

        Button exitButton = view.findViewById(R.id.exit);
        exitButton.setOnClickListener(v -> {
            session.signOut();
            navController.navigate(R.id.registrationFragment);
        });
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isLoggedIn()) {
            navController.navigate(R.id.registrationFragment);
        }
    }

    private boolean isLoggedIn() {
        return ((MainActivity) requireActivity()).getSessionManager().isLoggedIn();
    }
}
