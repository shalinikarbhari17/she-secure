package com.example.shesecure.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.shesecure.R;
import com.example.shesecure.activitypages.ComplaintActivity;
import com.example.shesecure.activitypages.NightSheltersActivity;
import com.example.shesecure.activitypages.ReportMissingActivity;
import com.example.shesecure.helper.SOSMessageManager;
import com.example.shesecure.services.ShakeDetectorService;
import com.example.shesecure.services.SpeedDetectionService;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private FusedLocationProviderClient fusedLocationClient;

    private final ActivityResultLauncher<String> requestCallPhonePermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    dialEmergencyNumber();
                } else {
                    Toast.makeText(requireContext(), "Phone permission is required to make emergency calls.", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String[]> requestSosPermissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (Boolean.TRUE.equals(result.get(Manifest.permission.SEND_SMS)) &&
                        Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))) {
                    sendSosAlert();
                } else {
                    Toast.makeText(requireContext(), "SMS and Location permissions are required for SOS alerts.", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String[]> requestSensorPermissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                boolean allGranted = true;
                for (Boolean granted : result.values()) {
                    if (!granted) {
                        allGranted = false;
                        break;
                    }
                }
                if (allGranted) {
                    startServices();
                } else {
                    Toast.makeText(requireContext(), "Location and Body Sensor permissions are required for the services to run.", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext());
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        checkAndRequestSensorPermissions();

        Button sosButton = view.findViewById(R.id.sos_button);
        sosButton.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                requestSosPermissionsLauncher.launch(new String[]{Manifest.permission.SEND_SMS, Manifest.permission.ACCESS_FINE_LOCATION});
            } else {
                sendSosAlert();
            }
        });

        MaterialCardView dialerCard = view.findViewById(R.id.dialer_card);
        dialerCard.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                requestCallPhonePermissionLauncher.launch(Manifest.permission.CALL_PHONE);
            } else {
                dialEmergencyNumber();
            }
        });

        MaterialCardView giveComplaintCard = view.findViewById(R.id.give_complaint_card);
        giveComplaintCard.setOnClickListener(v -> {
            Intent complaintIntent = new Intent(requireActivity(), ComplaintActivity.class);
            startActivity(complaintIntent);
        });

        MaterialCardView reportMissingCard = view.findViewById(R.id.report_missing_card);
        reportMissingCard.setOnClickListener(v -> {
            Intent reportMissingIntent = new Intent(requireActivity(), ReportMissingActivity.class);
            startActivity(reportMissingIntent);
        });

        MaterialCardView shelterCard = view.findViewById(R.id.shelter_card);
        shelterCard.setOnClickListener(v -> {
            Intent shelterIntent = new Intent(requireActivity(), NightSheltersActivity.class);
            startActivity(shelterIntent);
        });
    }

    private void checkAndRequestSensorPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.BODY_SENSORS) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.BODY_SENSORS);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.BODY_SENSORS_BACKGROUND) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.BODY_SENSORS_BACKGROUND);
            }
        }

        if (!permissionsToRequest.isEmpty()) {
            requestSensorPermissionsLauncher.launch(permissionsToRequest.toArray(new String[0]));
        } else {
            startServices();
        }
    }

    private void startServices() {
        Intent shakeIntent = new Intent(requireActivity(), ShakeDetectorService.class);
        requireActivity().startService(shakeIntent);
        Intent speedIntent = new Intent(requireActivity(), SpeedDetectionService.class);
        requireActivity().startService(speedIntent);
    }

    private void sendSosAlert() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(requireContext(), "Location permission not granted.", Toast.LENGTH_SHORT).show();
            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(requireActivity(), location -> {
                    if (location != null) {
                        SOSMessageManager sosMessageManager = new SOSMessageManager(requireContext());
                        sosMessageManager.sendSOSMessage(location);
                        Toast.makeText(requireContext(), "SOS alert sent!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(), "Could not get your location. Please try again.", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(requireActivity(), e -> {
                    Toast.makeText(requireContext(), "Failed to get location: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void dialEmergencyNumber() {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:100"));
        startActivity(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Intent intent = new Intent(requireActivity(), ShakeDetectorService.class);
        requireActivity().stopService(intent);
        Intent speedIntent = new Intent(requireActivity(), SpeedDetectionService.class);
        requireActivity().stopService(speedIntent);
    }
}
