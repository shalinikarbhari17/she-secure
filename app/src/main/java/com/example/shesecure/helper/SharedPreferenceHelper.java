package com.example.shesecure.helper;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.shesecure.models.Contact;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SharedPreferenceHelper {
    private static final String SHARED_PREFS_KEY = "MySharedPrefs";
    private static final String CONTACTS_KEY = "Contacts";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public SharedPreferenceHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(SHARED_PREFS_KEY, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveContacts(List<Contact> contacts) {
        String json = gson.toJson(contacts);
        sharedPreferences.edit().putString(CONTACTS_KEY, json).apply();
    }

    public List<Contact> getContacts() {
        String json = sharedPreferences.getString(CONTACTS_KEY, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<Contact>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public void addContact(Contact contact) {
        List<Contact> contacts = getContacts();
        contacts.add(contact);
        saveContacts(contacts);
    }
}
