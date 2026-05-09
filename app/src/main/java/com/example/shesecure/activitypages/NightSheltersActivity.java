package com.example.shesecure.activitypages;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.shesecure.R;
import com.example.shesecure.adapters.ShelterAdapter;
import com.example.shesecure.model.Shelter;
import com.example.shesecure.viewmodels.ShelterViewModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NightSheltersActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private static final int CALL_PHONE_PERMISSION_REQUEST_CODE = 2;
    private MapView mapView;
    private GoogleMap googleMap;
    private RecyclerView sheltersRecyclerView;
    private ShelterAdapter shelterAdapter;
    private List<Shelter> shelterList = new ArrayList<>();
    private FusedLocationProviderClient fusedLocationClient;
    private ShelterViewModel shelterViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_night_shelters);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        mapView = findViewById(R.id.map_view);
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        sheltersRecyclerView = findViewById(R.id.shelters_recycler_view);
        sheltersRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        shelterAdapter = new ShelterAdapter(shelterList, this);
        sheltersRecyclerView.setAdapter(shelterAdapter);

        shelterViewModel = new ViewModelProvider(this).get(ShelterViewModel.class);
        shelterViewModel.getShelters().observe(this, shelters -> {
            shelterList.clear();
            shelterList.addAll(shelters);
            shelterAdapter.notifyDataSetChanged();
            addMapMarkers();
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocationAndSortShelters();
            }
        });

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getCurrentLocationAndSortShelters();
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, CALL_PHONE_PERMISSION_REQUEST_CODE);
        }
    }

    private void getCurrentLocationAndSortShelters() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        sortSheltersByDistance(location);
                    }
                });
    }

    private void sortSheltersByDistance(Location currentLocation) {
        for (Shelter shelter : shelterList) {
            if (shelter.getLocation() != null) {
                Location shelterLocation = new Location("");
                shelterLocation.setLatitude(shelter.getLocation().latitude);
                shelterLocation.setLongitude(shelter.getLocation().longitude);
                float distance = currentLocation.distanceTo(shelterLocation);
                shelter.setDistance(distance);
            }
        }

        Collections.sort(shelterList, (s1, s2) -> Float.compare(s1.getDistance(), s2.getDistance()));

        shelterAdapter.notifyDataSetChanged();
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        addMapMarkers();
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        googleMap.setMyLocationEnabled(true);
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(location.getLatitude(), location.getLongitude()), 11));
            }
        });
    }

    private void addMapMarkers() {
        if (googleMap != null) {
            googleMap.clear();
            for (Shelter shelter : shelterList) {
                if (shelter.getLocation() != null) {
                    googleMap.addMarker(new MarkerOptions().position(shelter.getLocation()).title(shelter.getName()));
                }
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocationAndSortShelters();
            } else {
                Toast.makeText(this, "Location permission is required to find nearby shelters.", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == CALL_PHONE_PERMISSION_REQUEST_CODE) {
            if (grantResults.length <= 0 || grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Call permission is required to make calls.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }
}
