package com.example.shesecure.activitypages;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.widget.Toast;

import com.example.shesecure.R;
import com.example.shesecure.fragments.HomeFragment;
import com.example.shesecure.fragments.PanicFragment;
import com.example.shesecure.fragments.ProfileFragment;
import com.example.shesecure.fragments.TabFragment;
import com.example.shesecure.fragments.TipsFragment;
import com.example.shesecure.helper.MessageSender;
import com.example.shesecure.helper.SharedPreferenceHelper;
import com.example.shesecure.models.Contact;
import com.example.shesecure.services.MyLocationService;
import com.example.shesecure.services.SpeedDetectionService;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class MainpageActivity extends AppCompatActivity {

    public static final String ACTION_SHOW_SPEED_DIALOG = "com.example.shesecure.SHOW_DIALOG";
    public static final String ACTION_ADDRESS_RESULT = "com.example.shesecure.ADDRESS_RESULT";
    public static final String EXTRA_ADDRESS = "com.example.shesecure.EXTRA_ADDRESS";

    private FragmentManager fragmentManager;
    private AlertDialog speedDialog;
    private CountDownTimer dialogTimer;

    private final HomeFragment homeFragment = new HomeFragment();
    private final PanicFragment panicFragment = new PanicFragment();
    private final TabFragment tabFragment = new TabFragment();
    private final TipsFragment tipsFragment = new TipsFragment();
    private final ProfileFragment profileFragment = new ProfileFragment();

    private Fragment activeFragment = homeFragment;
    private boolean isSpeedDialogReceiverRegistered = false;
    private boolean isAddressResultReceiverRegistered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mainpage);

        BottomNavigationView bnv = findViewById(R.id.bottomNavBar);
        fragmentManager = getSupportFragmentManager();

        fragmentManager.beginTransaction().add(R.id.fragmentContainer, profileFragment, "5").hide(profileFragment).commit();
        fragmentManager.beginTransaction().add(R.id.fragmentContainer, tipsFragment, "4").hide(tipsFragment).commit();
        fragmentManager.beginTransaction().add(R.id.fragmentContainer, tabFragment, "3").hide(tabFragment).commit();
        fragmentManager.beginTransaction().add(R.id.fragmentContainer, panicFragment, "2").hide(panicFragment).commit();
        fragmentManager.beginTransaction().add(R.id.fragmentContainer, homeFragment, "1").commit();

        registerReceivers();

        bnv.setOnItemSelectedListener(item -> {
            switch (item.getItemId()) {
                case R.id.bottom_home:
                    showFragment(homeFragment);
                    return true;
                case R.id.bottom_panic:
                    showFragment(panicFragment);
                    return true;
                case R.id.bottom_location:
                    showFragment(tabFragment);
                    return true;
                case R.id.bottom_tips:
                    showFragment(tipsFragment);
                    return true;
                case R.id.bottom_profile:
                    showFragment(profileFragment);
                    return true;
            }
            return false;
        });
    }

    private void showFragment(Fragment fragment) {
        if (!isFinishing() && !isDestroyed()) {
            fragmentManager.beginTransaction().hide(activeFragment).show(fragment).commit();
            activeFragment = fragment;
        }
    }

    private void registerReceivers() {
        IntentFilter speedFilter = new IntentFilter(ACTION_SHOW_SPEED_DIALOG);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.registerReceiver(this, speedDialogReceiver, speedFilter, ContextCompat.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(speedDialogReceiver, speedFilter);
        }
        isSpeedDialogReceiverRegistered = true;

        IntentFilter addressFilter = new IntentFilter(ACTION_ADDRESS_RESULT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.registerReceiver(this, addressResultReceiver, addressFilter, ContextCompat.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(addressResultReceiver, addressFilter);
        }
        isAddressResultReceiverRegistered = true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopService(new Intent(this, SpeedDetectionService.class));

        if (isSpeedDialogReceiverRegistered) {
            unregisterReceiver(speedDialogReceiver);
            isSpeedDialogReceiverRegistered = false;
        }

        if (isAddressResultReceiverRegistered) {
            unregisterReceiver(addressResultReceiver);
            isAddressResultReceiverRegistered = false;
        }

        if (dialogTimer != null) {
            dialogTimer.cancel();
        }
        if (speedDialog != null && speedDialog.isShowing()) {
            speedDialog.dismiss();
        }
    }

    private final BroadcastReceiver speedDialogReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (ACTION_SHOW_SPEED_DIALOG.equals(intent.getAction())) {
                showSpeedDetectionDialog();
            }
        }
    };

    private final BroadcastReceiver addressResultReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (ACTION_ADDRESS_RESULT.equals(intent.getAction())) {
                String address = intent.getStringExtra(EXTRA_ADDRESS);
                if (!TextUtils.isEmpty(address)) {
                    Toast.makeText(getApplicationContext(), "Current Address: " + address, Toast.LENGTH_SHORT).show();
                    SharedPreferenceHelper helper = new SharedPreferenceHelper(getApplicationContext());
                    List<Contact> contacts = helper.getContacts();
                    ArrayList<String> phoneNumbers = new ArrayList<>();
                    for (Contact contact : contacts) {
                        phoneNumbers.add(contact.getPhone());
                    }
                    new MessageSender(phoneNumbers, "I'm in " + address);
                } else {
                    Toast.makeText(getApplicationContext(), "Address not available", Toast.LENGTH_SHORT).show();
                }
            }
        }
    };

    private void startMyLocationService() {
        startService(new Intent(getApplicationContext(), MyLocationService.class));
    }

    private void showSpeedDetectionDialog() {
        if (isFinishing() || isDestroyed() || (speedDialog != null && speedDialog.isShowing())) {
            return;
        }

        if (dialogTimer != null) {
            dialogTimer.cancel();
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmation");
        builder.setMessage("Are you safe?");
        builder.setPositiveButton("Yes", (dialog, which) -> {
            if (dialogTimer != null) {
                dialogTimer.cancel();
            }
            dialog.dismiss();
        });
        builder.setNegativeButton("No", (dialog, which) -> {
            if (dialogTimer != null) {
                dialogTimer.cancel();
            }
            Toast.makeText(MainpageActivity.this, "Sending alert!", Toast.LENGTH_SHORT).show();
            startMyLocationService();
            dialog.dismiss();
        });

        speedDialog = builder.create();
        speedDialog.setCancelable(false);
        speedDialog.show();

        dialogTimer = new CountDownTimer(5000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {}

            @Override
            public void onFinish() {
                if (speedDialog != null && speedDialog.isShowing()) {
                    speedDialog.dismiss();
                    Toast.makeText(MainpageActivity.this, "Automatic alert sent!", Toast.LENGTH_SHORT).show();
                    startMyLocationService();
                }
            }
        }.start();
    }
}
