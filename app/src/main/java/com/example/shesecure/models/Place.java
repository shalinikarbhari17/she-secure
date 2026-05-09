package com.example.shesecure.models;

import android.location.Location;
import android.location.LocationManager;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.example.shesecure.helper.Converters;
import com.google.android.gms.maps.model.LatLng;

@Entity(tableName = "places")
@TypeConverters(Converters.class)
public class Place {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private LatLng latLng;

    @Ignore
    private Location location;
    @Ignore
    private boolean nearby;

    public Place(String name, LatLng latLng) {
        this.name = name;
        this.latLng = latLng;
        location = new Location(LocationManager.GPS_PROVIDER);
        location.setLatitude(latLng.latitude);
        location.setLongitude(latLng.longitude);
    }

    @Ignore
    public Place() { 
    
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Location getLocation() {
        if (location == null && latLng != null) {
            location = new Location(LocationManager.GPS_PROVIDER);
            location.setLatitude(latLng.latitude);
            location.setLongitude(latLng.longitude);
        }
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public LatLng getLatLng() {
        return latLng;
    }

    public void setLatLng(LatLng latLng) {
        this.latLng = latLng;
    }

    @Override
    public String toString() {
        return name;
    }
    public boolean isNearby() {
        return nearby;
    }

    public void setNearby(boolean nearby) {
        this.nearby = nearby;
    }
}
