package com.example.shesecure.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.shesecure.R;
import com.example.shesecure.database.AppDatabase;
import com.example.shesecure.helper.MessageSender;
import com.example.shesecure.helper.SharedPreferenceHelper;
import com.example.shesecure.models.Contact;
import com.example.shesecure.models.Place;
import com.example.shesecure.services.MyLocationService;
import com.example.shesecure.viewmodels.PlaceViewModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private static final float NEARBY_DISTANCE_THRESHOLD = 1000; // in meters

    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;

    private Marker currentLocationMarker;
    private PlaceViewModel placeViewModel;
    private final ExecutorService executorService = AppDatabase.databaseWriteExecutor;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    enableMyLocation();
                    startLocationUpdates();
                } else {
                    Toast.makeText(requireContext(), "Location permission is required to show the map.", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String> requestSendLocationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    sendCurrentLocation();
                } else {
                    Toast.makeText(requireContext(), "Location permission is required to send your location.", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        placeViewModel = new ViewModelProvider(this).get(PlaceViewModel.class);

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map_container);
        if (mapFragment == null) {
            mapFragment = SupportMapFragment.newInstance();
            getChildFragmentManager().beginTransaction().replace(R.id.map_container, mapFragment).commit();
        }
        mapFragment.getMapAsync(this);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext());
        FloatingActionButton fab = view.findViewById(R.id.sendMsg);
        fab.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                requestSendLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            } else {
                sendCurrentLocation();
            }
        });

        locationRequest = createLocationRequest();
        setupLocationCallback();
    }

    private void sendCurrentLocation() {
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(requireActivity(), location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();
                        String mapsLink = "https://www.google.com/maps/search/?api=1&query=" + latitude + "," + longitude;

                        SharedPreferenceHelper helper = new SharedPreferenceHelper(requireContext());
                        List<Contact> contacts = helper.getContacts();
                        if (contacts == null || contacts.isEmpty()) {
                            Toast.makeText(requireContext(), "No emergency contacts found.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        ArrayList<String> phoneNumbers = new ArrayList<>();
                        for (Contact contact : contacts) {
                            phoneNumbers.add(contact.getPhone());
                        }

                        new MessageSender(phoneNumbers, "I am in danger. My current location is: " + mapsLink);
                        Toast.makeText(requireContext(), "Location sent successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(), "Failed to get current location. Make sure GPS is enabled.", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(requireActivity(), e -> {
                    Toast.makeText(requireContext(), "Error getting location: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        this.googleMap = googleMap;
        enableMyLocation();
        setMapLongClickListener();
    }

    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            return;
        }

        googleMap.setMyLocationEnabled(true);

        fusedLocationClient.getLastLocation().addOnSuccessListener(requireActivity(), location -> {
            if (location != null && googleMap != null) {
                addCurrentLocationMarker(location);
            }
        });
    }

    private void addCurrentLocationMarker(Location location) {
        LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());

        if (currentLocationMarker != null) {
            currentLocationMarker.setPosition(currentLatLng);
        } else {
            currentLocationMarker = googleMap.addMarker(new MarkerOptions()
                    .position(currentLatLng)
                    .title("Current Location")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)));
        }

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f));
    }

    private void setMapLongClickListener() {
        googleMap.setOnMapLongClickListener(latLng -> {
            executorService.execute(() -> {
                String placeName = getPlaceNameFromCoordinates(latLng);
                Place newPlace = new Place(placeName, latLng);
                placeViewModel.addPlace(newPlace);

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Place added: " + newPlace.getName(), Toast.LENGTH_SHORT).show();
                });
            });
        });
    }

    private String getPlaceNameFromCoordinates(LatLng latLng) {
        if (!Geocoder.isPresent()) {
            return "Unknown Place";
        }
        Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                return address.getAddressLine(0);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "Unknown Place";
    }

    private void setupLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location lastLocation = locationResult.getLastLocation();
                if (lastLocation != null) {
                    addCurrentLocationMarker(lastLocation);
                    checkNearbyPlaces(lastLocation);
                }
            }
        };
    }

    private void checkNearbyPlaces(Location currentLocation) {
        List<Place> places = placeViewModel.getAllPlaces().getValue();
        if (places == null) {
            return;
        }

        for (Place place : new ArrayList<>(places)) {
            Location placeLocation = new Location("");
            placeLocation.setLatitude(place.getLatLng().latitude);
            placeLocation.setLongitude(place.getLatLng().longitude);

            if (currentLocation.distanceTo(placeLocation) <= NEARBY_DISTANCE_THRESHOLD) {
                SharedPreferenceHelper helper = new SharedPreferenceHelper(requireContext());
                List<Contact> contacts = helper.getContacts();
                ArrayList<String> phoneNumbers = new ArrayList<>();
                for (Contact contact : contacts) {
                    phoneNumbers.add(contact.getPhone());
                }

                new MessageSender(phoneNumbers, "I reached near " + place.getName());
                Toast.makeText(requireContext(), "You are near: " + place.getName(), Toast.LENGTH_SHORT).show();
                placeViewModel.removePlace(place);
            }
        }
    }

    private LocationRequest createLocationRequest() {
        return new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
                .setMinUpdateIntervalMillis(2000)
                .build();
    }

    @Override
    public void onResume() {
        super.onResume();
        startLocationUpdates();
    }

    @Override
    public void onPause() {
        super.onPause();
        stopLocationUpdates();
    }

    private void startLocationUpdates() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
    }

    private void stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback);
    }
}
