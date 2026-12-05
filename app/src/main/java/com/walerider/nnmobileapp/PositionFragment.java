package com.walerider.nnmobileapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.walerider.nnmobileapp.data.AppDatabase;
import com.walerider.nnmobileapp.data.Position;
import com.walerider.nnmobileapp.data.SessionManager;

/**
 * Details of a single position: photo, title, address and an
 * "add to favorites" action.
 */
public class PositionFragment extends Fragment {

    private Position position;

    public PositionFragment() {
    }

    public static PositionFragment newInstance(Position position) {
        PositionFragment fragment = new PositionFragment();
        Bundle args = new Bundle();
        args.putString(Position.ARG_TITLE, position.getTitle());
        args.putString(Position.ARG_COORDINATES, position.getCoordinates());
        args.putString(Position.ARG_ADDRESS, position.getAddress());
        args.putInt(Position.ARG_PHOTO, position.getPhotoResId());
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = getArguments();
        if (args != null) {
            position = new Position(
                    args.getString(Position.ARG_TITLE),
                    args.getString(Position.ARG_COORDINATES),
                    args.getString(Position.ARG_ADDRESS),
                    args.getInt(Position.ARG_PHOTO));
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_position, container, false);
        MainActivity activity = (MainActivity) requireActivity();
        AppDatabase database = activity.getDatabase();
        SessionManager session = activity.getSessionManager();

        ImageView imageView = view.findViewById(R.id.imageViewPosition);
        TextView titleTextView = view.findViewById(R.id.titleTextPosition);
        TextView addressTextView = view.findViewById(R.id.addressTextPosition);
        Button addToFavoritesButton = view.findViewById(R.id.addToFavorites);

        imageView.setImageResource(position.getPhotoResId());
        titleTextView.setText(position.getTitle());
        addressTextView.setText(position.getAddress());

        addToFavoritesButton.setOnClickListener(v -> {
            if (!session.isLoggedIn()) {
                Toast.makeText(requireContext(),
                        R.string.login_to_add_favorites, Toast.LENGTH_LONG).show();
                return;
            }
            database.addFavorite(session.getLogin(), position.getTitle());
        });
        return view;
    }
}
