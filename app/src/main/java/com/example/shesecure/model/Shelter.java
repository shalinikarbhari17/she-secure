package com.example.shesecure.model;

import com.google.android.gms.maps.model.LatLng;

public class Shelter {
    private String name;
    private LocationData location;
    private float distance;
    private String contact;
    private String type;

    public String getName() {
        return name;
    }

    public LatLng getLocation() {
        if (location != null) {
            return new LatLng(location.latitude, location.longitude);
        }
        return null;
    }

    public float getDistance() {
        return distance;
    }

    public void setDistance(float distance) {
        this.distance = distance;
    }

    public String getContact() {
        return contact;
    }

    public String getType() {
        return type;
    }

    public static class LocationData {
        public double latitude;
        public double longitude;
    }
}
