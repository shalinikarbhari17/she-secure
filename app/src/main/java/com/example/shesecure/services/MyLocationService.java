package com.example.shesecure.services;

import android.Manifest;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import com.example.shesecure.activitypages.MainpageActivity;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MyLocationService extends Service {

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        getCurrentLocation();
        return START_NOT_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    public void getCurrentLocation() {
        FusedLocationProviderClient fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            sendAddressBroadcast("Permission not granted");
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                String address = getAddressFromLocation(location);
                sendAddressBroadcast(address);
            } else {
                sendAddressBroadcast("Location not available");
            }
            stopSelf(); // Stop the service after getting the location
        });
    }

    private String getAddressFromLocation(Location location) {
        if (!Geocoder.isPresent()) {
            return "Geocoder not available";
        }
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
            if (addresses != null && !addresses.isEmpty()) {
                return addresses.get(0).getAddressLine(0);
            } else {
                return "Address not found";
            }
        } catch (IOException e) {
            e.printStackTrace();
            return "Error fetching address";
        }
    }

    private void sendAddressBroadcast(String address) {
        Intent intent = new Intent(MainpageActivity.ACTION_ADDRESS_RESULT);
        intent.putExtra(MainpageActivity.EXTRA_ADDRESS, address);
        sendBroadcast(intent);
    }
}
