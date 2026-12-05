package com.walerider.nnmobileapp;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.walerider.nnmobileapp.data.AppDatabase;
import com.walerider.nnmobileapp.data.Position;
import com.yandex.mapkit.geometry.Point;
import com.yandex.mapkit.map.CameraPosition;
import com.yandex.mapkit.map.IconStyle;
import com.yandex.mapkit.map.MapObjectTapListener;
import com.yandex.mapkit.map.PlacemarkMapObject;
import com.yandex.mapkit.mapview.MapView;
import com.yandex.runtime.image.ImageProvider;

import java.util.List;

/**
 * Map screen: shows all known positions as placemarks and centers the camera
 * on the user's current location (or on a position passed via arguments).
 */
public class HomeFragment extends Fragment {

    private static final int PERMISSION_REQUEST_CODE = 44;
    private static final float DEFAULT_ZOOM = 17f;
    private static final float PIN_SCALE = 0.05f;

    private MapView mapView;
    private AppDatabase database;
    private FusedLocationProviderClient fusedLocationClient;

    @Nullable
    private Position targetPosition;

    public HomeFragment() {
    }

    /** Creates a fragment that opens the map centered on the given position. */
    public static HomeFragment newInstanceForPosition(Position position) {
        HomeFragment fragment = new HomeFragment();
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
        if (args != null && args.containsKey(Position.ARG_TITLE)) {
            targetPosition = new Position(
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
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        MainActivity activity = (MainActivity) requireActivity();
        database = activity.getDatabase();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity);

        mapView = view.findViewById(R.id.mapview);
        addPositionPlacemarks();

        FloatingActionButton myLocationButton = view.findViewById(R.id.buttonMyLocation);
        myLocationButton.setOnClickListener(v -> moveToUserLocation());

        moveCameraToLastKnownLocation();
        return view;
    }

    /** Re-centers the map on the user's current location (used by the FAB). */
    private void moveToUserLocation() {
        targetPosition = null;
        moveCameraToLastKnownLocation();
    }

    private void addPositionPlacemarks() {
        List<Position> positions = database.getAllPositions();
        for (Position position : positions) {
            PlacemarkMapObject placemark = mapView.getMap().getMapObjects()
                    .addPlacemark(new Point(position.getLatitude(), position.getLongitude()),
                            ImageProvider.fromResource(requireContext(), R.drawable.pin));
            IconStyle iconStyle = new IconStyle();
            iconStyle.setScale(PIN_SCALE);
            placemark.setIconStyle(iconStyle);
            placemark.setUserData(position);
            placemark.addTapListener(placemarkTapListener);
        }
    }

    private final MapObjectTapListener placemarkTapListener = (mapObject, point) -> {
        if (mapObject.getUserData() instanceof Position) {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainerView,
                            PositionFragment.newInstance((Position) mapObject.getUserData()))
                    .addToBackStack(null)
                    .commit();
        }
        return true;
    };

    @SuppressLint("MissingPermission")
    private void moveCameraToLastKnownLocation() {
        if (!hasLocationPermissions()) {
            requestLocationPermissions();
            return;
        }
        if (!isLocationEnabled()) {
            promptToEnableLocation();
            return;
        }
        if (targetPosition != null) {
            centerOn(targetPosition.getLatitude(), targetPosition.getLongitude());
            return;
        }
        fusedLocationClient.getLastLocation().addOnCompleteListener(requireActivity(), task -> {
            Location location = task.getResult();
            if (location == null) {
                requestNewLocationData();
            } else {
                centerOn(location.getLatitude(), location.getLongitude());
                addUserPlacemark(location.getLatitude(), location.getLongitude());
            }
        });
    }

    private void centerOn(double latitude, double longitude) {
        mapView.getMap().move(new CameraPosition(new Point(latitude, longitude),
                DEFAULT_ZOOM, 0, 0));
    }

    @SuppressLint("MissingPermission")
    private void requestNewLocationData() {
        LocationRequest request = LocationRequest.create()
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                .setInterval(5)
                .setFastestInterval(0)
                .setNumUpdates(1);
        fusedLocationClient.requestLocationUpdates(request, locationCallback,
                android.os.Looper.myLooper());
    }

    private final LocationCallback locationCallback = new LocationCallback() {
        @Override
        public void onLocationResult(LocationResult locationResult) {
            Location lastLocation = locationResult.getLastLocation();
            if (lastLocation == null || !isAdded()) {
                return;
            }
            if (targetPosition == null) {
                centerOn(lastLocation.getLatitude(), lastLocation.getLongitude());
            }
            addUserPlacemark(lastLocation.getLatitude(), lastLocation.getLongitude());
        }
    };

    private void addUserPlacemark(double latitude, double longitude) {
        PlacemarkMapObject userPlacemark = mapView.getMap().getMapObjects()
                .addPlacemark(new Point(latitude, longitude),
                        ImageProvider.fromResource(requireContext(), R.drawable.user_on_map));
        IconStyle iconStyle = new IconStyle();
        iconStyle.setScale(PIN_SCALE);
        userPlacemark.setIconStyle(iconStyle);
    }

    private boolean hasLocationPermissions() {
        Context context = requireContext();
        return ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean isLocationEnabled() {
        LocationManager locationManager =
                (LocationManager) requireContext().getSystemService(Context.LOCATION_SERVICE);
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                || locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    private void requestLocationPermissions() {
        ActivityCompat.requestPermissions(requireActivity(), new String[]{
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_REQUEST_CODE);
    }

    private void promptToEnableLocation() {
        android.widget.Toast.makeText(requireContext(),
                R.string.turn_on_location, android.widget.Toast.LENGTH_LONG).show();
        startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
    }
}
