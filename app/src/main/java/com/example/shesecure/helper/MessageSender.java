package com.example.shesecure.helper;

import android.telephony.SmsManager;
import java.util.ArrayList;

public class MessageSender {
    private ArrayList<String> contacts;
    private String message;

    public MessageSender(ArrayList<String> contacts, String message) {
        this.contacts = contacts;
        this.message = message;
        sendMessages();
    }

    private void sendMessages() {
        SmsManager smsManager = SmsManager.getDefault();
        for (String contact : contacts) {
            try {
                smsManager.sendTextMessage(contact, null, message, null, null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
