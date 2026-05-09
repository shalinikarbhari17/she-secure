package com.example.shesecure.activitypages;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.shesecure.R;
import com.example.shesecure.adapters.ContactAdapter;
import com.example.shesecure.helper.SharedPreferenceHelper;
import com.example.shesecure.models.Contact;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class EditContactsActivity extends AppCompatActivity implements ContactAdapter.OnContactClickListener {

    private static final int REQUEST_CALL_PHONE = 1;
    private static final int REQUEST_PERMISSIONS = 2;
    private static final int CONTACT_PICKER_REQUEST = 3;
    private ContactAdapter contactAdapter;
    private List<Contact> contactList;
    private SharedPreferenceHelper sharedPreferenceHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_contacts);

        sharedPreferenceHelper = new SharedPreferenceHelper(this);
        contactList = sharedPreferenceHelper.getContacts();
        if (contactList == null) {
            contactList = new ArrayList<>();
        }

        RecyclerView contactsRecyclerView = findViewById(R.id.contacts_recycler_view);
        contactsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        contactAdapter = new ContactAdapter(contactList);
        contactAdapter.setOnContactClickListener(this);
        contactsRecyclerView.setAdapter(contactAdapter);

        FloatingActionButton fabAddContact = findViewById(R.id.fab_add_contact);
        fabAddContact.setOnClickListener(v -> openContactsPicker());

        ItemTouchHelper.SimpleCallback itemTouchHelperCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    contactList.remove(position);
                    sharedPreferenceHelper.saveContacts(contactList);
                    contactAdapter.notifyItemRemoved(position);
                }
            }
        };

        new ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(contactsRecyclerView);
        checkAndRequestPermissions();
    }

    private void openContactsPicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
        startActivityForResult(intent, CONTACT_PICKER_REQUEST);
    }

    private void checkAndRequestPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BODY_SENSORS) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.BODY_SENSORS);
        }

        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this, permissionsToRequest.toArray(new String[0]), REQUEST_PERMISSIONS);
        }
    }

    private void showAddContactDialog(Contact contact, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(contact == null ? "Add Contact" : "Edit Contact");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_contact, null);
        builder.setView(view);

        EditText nameEditText = view.findViewById(R.id.name_edit_text);
        EditText phoneEditText = view.findViewById(R.id.phone_edit_text);

        if (contact != null) {
            nameEditText.setText(contact.getName());
            phoneEditText.setText(contact.getPhone());
        }

        builder.setPositiveButton(contact == null ? "Add" : "Save", (dialog, which) -> {
            String name = nameEditText.getText().toString();
            String phone = phoneEditText.getText().toString();

            if (!TextUtils.isEmpty(name) && !TextUtils.isEmpty(phone)) {
                if (contact == null) {
                    Contact newContact = new Contact(name, phone);
                    contactList.add(newContact);
                    sharedPreferenceHelper.saveContacts(contactList);
                    contactAdapter.notifyItemInserted(contactList.size() - 1);
                } else {
                    contact.setName(name);
                    contact.setPhone(phone);
                    sharedPreferenceHelper.saveContacts(contactList);
                    contactAdapter.notifyItemChanged(position);
                }
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    @Override
    public void onEditClick(int position) {
        showAddContactDialog(contactList.get(position), position);
    }

    @Override
    public void onCallClick(int position) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PHONE);
        } else {
            startCall(position);
        }
    }

    private void startCall(int position) {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + contactList.get(position).getPhone()));
        startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CONTACT_PICKER_REQUEST && resultCode == RESULT_OK) {
            Uri contactUri = data.getData();
            if (contactUri != null) {
                String[] projection = new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER};
                Cursor cursor = getContentResolver().query(contactUri, projection, null, null, null);
                if (cursor != null && cursor.moveToFirst()) {
                    @SuppressLint("Range") String name = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
                    @SuppressLint("Range") String number = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                    Contact newContact = new Contact(name, number);
                    contactList.add(newContact);
                    sharedPreferenceHelper.saveContacts(contactList);
                    contactAdapter.notifyItemInserted(contactList.size() - 1);
                }
                if (cursor != null) {
                    cursor.close();
                }
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALL_PHONE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission was granted, you can now initiate the call
            } else {
                // Permission denied, handle accordingly
            }
        } else if (requestCode == REQUEST_PERMISSIONS) {
            // Handle location and body sensor permissions result
            if (grantResults.length > 0 && permissions.length == grantResults.length) {
                for (int i = 0; i < permissions.length; i++) {
                    if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                        Log.d("Permissions", "Permission granted for " + permissions[i]);
                    } else {
                        Log.d("Permissions", "Permission denied for " + permissions[i]);
                    }
                }
            }
        }
    }
}
