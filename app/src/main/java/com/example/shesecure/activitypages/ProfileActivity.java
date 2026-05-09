package com.example.shesecure.activitypages;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.shesecure.R;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private ImageView profileImageView;
    private EditText fullNameEditText, emailEditText, phoneNumberEditText, ageEditText, dobEditText, travelRouteEditText, addressEditText;
    private TextInputLayout fullNameLayout, emailLayout, phoneNumberLayout, ageLayout, dobLayout, travelRouteLayout, addressLayout;
    private Button editButton, saveButton;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        profileImageView = findViewById(R.id.profile_image);
        fullNameEditText = findViewById(R.id.full_name_edit_text);
        emailEditText = findViewById(R.id.email_edit_text);
        phoneNumberEditText = findViewById(R.id.phone_number_edit_text);
        ageEditText = findViewById(R.id.age_edit_text);
        dobEditText = findViewById(R.id.dob_edit_text);
        travelRouteEditText = findViewById(R.id.travel_route_edit_text);
        addressEditText = findViewById(R.id.address_edit_text);

        fullNameLayout = (TextInputLayout) fullNameEditText.getParent().getParent();
        emailLayout = (TextInputLayout) emailEditText.getParent().getParent();
        phoneNumberLayout = (TextInputLayout) phoneNumberEditText.getParent().getParent();
        ageLayout = (TextInputLayout) ageEditText.getParent().getParent();
        dobLayout = (TextInputLayout) dobEditText.getParent().getParent();
        travelRouteLayout = (TextInputLayout) travelRouteEditText.getParent().getParent();
        addressLayout = (TextInputLayout) addressEditText.getParent().getParent();

        editButton = findViewById(R.id.edit_button);
        saveButton = findViewById(R.id.save_button);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        editButton.setOnClickListener(v -> enableEditing());
        saveButton.setOnClickListener(v -> saveProfile());

        dobEditText.setOnClickListener(v -> {
            if (dobEditText.isEnabled()) {
                showDatePicker();
            }
        });

        loadUserProfile();
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> dobEditText.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1), year, month, day);
        datePickerDialog.show();
    }

    private void loadUserProfile() {
        if (currentUser != null) {
            FirebaseFirestore.getInstance().collection("users").document(currentUser.getUid()).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            fullNameEditText.setText(documentSnapshot.getString("displayName"));
                            emailEditText.setText(documentSnapshot.getString("email"));
                            phoneNumberEditText.setText(documentSnapshot.getString("phoneNumber"));
                            ageEditText.setText(documentSnapshot.getString("age"));
                            dobEditText.setText(documentSnapshot.getString("dob"));
                            travelRouteEditText.setText(documentSnapshot.getString("travelRoute"));
                            addressEditText.setText(documentSnapshot.getString("address"));
                        }
                    });

            if (currentUser.getPhotoUrl() != null) {
                Glide.with(this).load(currentUser.getPhotoUrl()).into(profileImageView);
            } else {
                Glide.with(this).load(R.drawable.ic_person).into(profileImageView);
            }
        }
    }

    private void enableEditing() {
        fullNameEditText.setEnabled(true);
        emailEditText.setEnabled(true);
        phoneNumberEditText.setEnabled(true);
        ageEditText.setEnabled(true);
        dobEditText.setEnabled(true);
        travelRouteEditText.setEnabled(true);
        addressEditText.setEnabled(true);
        editButton.setVisibility(View.GONE);
        saveButton.setVisibility(View.VISIBLE);
    }

    private void saveProfile() {
        String fullName = fullNameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phoneNumber = phoneNumberEditText.getText().toString().trim();
        String age = ageEditText.getText().toString().trim();
        String dob = dobEditText.getText().toString().trim();
        String travelRoute = travelRouteEditText.getText().toString().trim();
        String address = addressEditText.getText().toString().trim();

        if (!validateInput(fullName, email, phoneNumber, age, dob, travelRoute, address)) {
            return;
        }

        Map<String, Object> user = new HashMap<>();
        user.put("displayName", fullName);
        user.put("email", email);
        user.put("phoneNumber", phoneNumber);
        user.put("age", age);
        user.put("dob", dob);
        user.put("travelRoute", travelRoute);
        user.put("address", address);

        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                .setDisplayName(fullName)
                .build();

        currentUser.updateProfile(profileUpdates).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                FirebaseFirestore.getInstance().collection("users").document(currentUser.getUid()).set(user)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(ProfileActivity.this, "Information saved successfully", Toast.LENGTH_SHORT).show();
                            disableEditing();
                            loadUserProfile();
                        })
                        .addOnFailureListener(e -> Toast.makeText(ProfileActivity.this, "Failed to update information", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private boolean validateInput(String fullName, String email, String phoneNumber, String age, String dob, String travelRoute, String address) {
        boolean isValid = true;

        fullNameLayout.setError(null);
        emailLayout.setError(null);
        phoneNumberLayout.setError(null);
        ageLayout.setError(null);
        dobLayout.setError(null);
        travelRouteLayout.setError(null);
        addressLayout.setError(null);

        if (TextUtils.isEmpty(fullName)) {
            fullNameLayout.setError("Full name is required");
            isValid = false;
        }
        if (TextUtils.isEmpty(email)) {
            emailLayout.setError("Email is required");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError("Invalid email format");
            isValid = false;
        }
        if (TextUtils.isEmpty(phoneNumber)) {
            phoneNumberLayout.setError("Phone number is required");
            isValid = false;
        }
        if (TextUtils.isEmpty(age)) {
            ageLayout.setError("Age is required");
            isValid = false;
        }
        if (TextUtils.isEmpty(dob)) {
            dobLayout.setError("Date of birth is required");
            isValid = false;
        }
        if (TextUtils.isEmpty(travelRoute)) {
            travelRouteLayout.setError("Travel route is required");
            isValid = false;
        }
        if (TextUtils.isEmpty(address)) {
            addressLayout.setError("Address is required");
            isValid = false;
        }

        return isValid;
    }

    private void disableEditing() {
        fullNameEditText.setEnabled(false);
        emailEditText.setEnabled(false);
        phoneNumberEditText.setEnabled(false);
        ageEditText.setEnabled(false);
        dobEditText.setEnabled(false);
        travelRouteEditText.setEnabled(false);
        addressEditText.setEnabled(false);
        editButton.setVisibility(View.VISIBLE);
        saveButton.setVisibility(View.GONE);
    }
}
