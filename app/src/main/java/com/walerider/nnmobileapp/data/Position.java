package com.walerider.nnmobileapp.data;

import android.text.TextUtils;

/**
 * A point of interest stored in the {@code positions} table.
 */
public class Position {

    public static final String ARG_TITLE = "position_title";
    public static final String ARG_COORDINATES = "position_coordinates";
    public static final String ARG_ADDRESS = "position_address";
    public static final String ARG_PHOTO = "position_photo";

    private final String title;
    private final String coordinates;
    private final String address;
    private final int photoResId;

    public Position(String title, String coordinates, String address, int photoResId) {
        this.title = title;
        this.coordinates = coordinates;
        this.address = address;
        this.photoResId = photoResId;
    }

    public String getTitle() {
        return title;
    }

    public String getCoordinates() {
        return coordinates;
    }

    public String getAddress() {
        return address;
    }

    public int getPhotoResId() {
        return photoResId;
    }

    /** Latitude part of the {@code "lat,lon"} coordinates string. */
    public double getLatitude() {
        return parseCoordinate(0);
    }

    /** Longitude part of the {@code "lat,lon"} coordinates string. */
    public double getLongitude() {
        return parseCoordinate(1);
    }

    private double parseCoordinate(int index) {
        if (TextUtils.isEmpty(coordinates)) {
            return 0;
        }
        String[] parts = coordinates.split(",");
        if (index >= parts.length) {
            return 0;
        }
        try {
            return Double.parseDouble(parts[index].trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
