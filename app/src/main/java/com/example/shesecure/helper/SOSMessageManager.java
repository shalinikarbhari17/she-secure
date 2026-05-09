package com.example.shesecure.helper;

import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.Looper;
import android.telephony.SmsManager;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.shesecure.database.AppDatabase;
import com.example.shesecure.models.Contact;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

public class SOSMessageManager {

    private final Context context;
    private final ExecutorService executorService;

    public SOSMessageManager(Context context) {
        this.context = context;
        this.executorService = AppDatabase.databaseWriteExecutor;
    }

    public void sendSOSMessage(Location location) {
        SharedPreferenceHelper sharedPreferenceHelper = new SharedPreferenceHelper(context);
        List<Contact> contactList = sharedPreferenceHelper.getContacts();
        ArrayList<String> contacts = new ArrayList<>();
        for (Contact contact : contactList) {
            contacts.add(contact.getPhone());
        }

        String message = "SOS! I need help! My current location is: https://www.google.com/maps/search/?api=1&query=" + location.getLatitude() + "," + location.getLongitude();

        sendSMS(contacts, message);
    }

    public void sendCustomMessage(Location location, String customMessage) {
        SharedPreferenceHelper sharedPreferenceHelper = new SharedPreferenceHelper(context);
        List<Contact> contactList = sharedPreferenceHelper.getContacts();
        ArrayList<String> contacts = new ArrayList<>();
        for (Contact contact : contactList) {
            contacts.add(contact.getPhone());
        }

        String message = customMessage;
        if (location != null) {
            message += " My current location is: https://www.google.com/maps/search/?api=1&query=" + location.getLatitude() + "," + location.getLongitude();
        }

        sendSMS(contacts, message);
    }

    private void sendSMS(ArrayList<String> contacts, String message) {
        executorService.execute(() -> {
            try {
                SmsManager smsManager = SmsManager.getDefault();
                for (String contact : contacts) {
                    smsManager.sendTextMessage(contact, null, message, null, null);
                }
                showToast("SOS message sent.");
            } catch (Exception e) {
                e.printStackTrace();
                showToast("Failed to send SOS message.");
            }
        });
    }

    public void sendSOSVideo(Uri videoUri) {
        SharedPreferenceHelper sharedPreferenceHelper = new SharedPreferenceHelper(context);
        List<Contact> contactList = sharedPreferenceHelper.getContacts();
        ArrayList<String> contacts = new ArrayList<>();
        for (Contact contact : contactList) {
            contacts.add(contact.getPhone());
        }

        if (contacts.isEmpty()) {
            return;
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("video/*");
        intent.putExtra(Intent.EXTRA_STREAM, videoUri);
        intent.putExtra(Intent.EXTRA_SUBJECT, "SOS Video");
        intent.putExtra(Intent.EXTRA_TEXT, "SOS! I need help! I\'ve recorded this video.");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        String separator = ";";
        if (android.os.Build.MANUFACTURER.equalsIgnoreCase("samsung")) {
            separator = ",";
        }
        String contactNumbers = TextUtils.join(separator, contacts);

        intent.putExtra("address", contactNumbers);

        Intent chooser = Intent.createChooser(intent, "Send SOS Video via:");
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(chooser);
    }

    public void sendAlert(Location location) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Confirm SOS");
        builder.setMessage("Sending SOS in 5 seconds...");
        builder.setCancelable(false);
        builder.setNegativeButton("Cancel", (dialog, which) -> {
            // Cancel SOS
        });

        AlertDialog dialog = builder.create();
        dialog.show();

        new CountDownTimer(5000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                dialog.setMessage("Sending SOS in " + (millisUntilFinished / 1000) + " seconds...");
            }

            @Override
            public void onFinish() {
                dialog.dismiss();
                sendSOSMessage(location);
            }
        }.start();
    }

    private void showToast(String message) {
        new android.os.Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show());
    }
}
