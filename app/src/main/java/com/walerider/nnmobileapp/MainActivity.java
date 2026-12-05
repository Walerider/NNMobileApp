package com.walerider.nnmobileapp;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.walerider.nnmobileapp.data.AppDatabase;
import com.walerider.nnmobileapp.data.SessionManager;
import com.yandex.mapkit.MapKitFactory;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MapKitFactory.setApiKey(getString(R.string.yandex_mapkit_api_key));
        setContentView(R.layout.activity_main);

        // Ensures the database (and its seed data) is created on first launch.
        AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.fragmentContainerView);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        NavController navController = navHostFragment.getNavController();
        NavigationUI.setupWithNavController(bottomNavigationView, navController);
    }

    @Override
    protected void onStart() {
        super.onStart();
        MapKitFactory.getInstance().onStart();
    }

    @Override
    protected void onStop() {
        MapKitFactory.getInstance().onStop();
        super.onStop();
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public AppDatabase getDatabase() {
        return AppDatabase.getInstance(this);
    }
}
