package com.walerider.nnmobileapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.RecyclerView;

import com.walerider.nnmobileapp.data.AppDatabase;
import com.walerider.nnmobileapp.data.Position;
import com.walerider.nnmobileapp.data.SessionManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows the favorite places of the logged-in user.
 */
public class FavoritesFragment extends Fragment {

    private final List<Position> favoritePositions = new ArrayList<>();
    private TextView favoritesInfo;

    public FavoritesFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);
        MainActivity activity = (MainActivity) requireActivity();
        SessionManager session = activity.getSessionManager();
        AppDatabase database = activity.getDatabase();

        favoritesInfo = view.findViewById(R.id.favoritesInfo);
        RecyclerView recyclerView = view.findViewById(R.id.RecView);

        if (!session.isLoggedIn()) {
            favoritesInfo.setText(R.string.not_logged_in);
            return view;
        }

        favoritePositions.clear();
        favoritePositions.addAll(database.getFavorites(session.getLogin()));

        if (favoritePositions.isEmpty()) {
            favoritesInfo.setText(R.string.no_favorites);
        } else {
            recyclerView.setAdapter(new FavoritesAdapter(favoritePositions, this::openOnMap));
        }
        return view;
    }

    /** Opens HomeFragment with the map centered on the given position. */
    private void openOnMap(Position position) {
        NavHostFragment navHostFragment = (NavHostFragment) requireActivity()
                .getSupportFragmentManager().findFragmentById(R.id.fragmentContainerView);
        NavController navController = navHostFragment.getNavController();

        Bundle args = new Bundle();
        args.putString(Position.ARG_TITLE, position.getTitle());
        args.putString(Position.ARG_COORDINATES, position.getCoordinates());
        args.putString(Position.ARG_ADDRESS, position.getAddress());
        args.putInt(Position.ARG_PHOTO, position.getPhotoResId());
        navController.navigate(R.id.homeFragment, args);
    }
}
