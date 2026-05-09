package com.example.shesecure.helper;

import androidx.room.TypeConverter;

import com.google.android.gms.maps.model.LatLng;

public class Converters {
    @TypeConverter
    public static String fromLatLng(LatLng latLng) {
        if (latLng == null) {
            return null;
        }
        return latLng.latitude + "," + latLng.longitude;
    }

    @TypeConverter
    public static LatLng toLatLng(String latLngString) {
        if (latLngString == null) {
            return null;
        }
        String[] parts = latLngString.split(",");
        return new LatLng(Double.parseDouble(parts[0]), Double.parseDouble(parts[1]));
    }
}
