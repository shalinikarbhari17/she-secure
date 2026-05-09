package com.example.shesecure.activitypages;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.example.shesecure.R;
import com.example.shesecure.viewmodels.SignupViewModel;

public class SignupActivity extends AppCompatActivity {

    private EditText mail, pass, rePass;
    private SignupViewModel signupViewModel;
    private ProgressBar progressBar;
    private Button btnSignup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_signup);

            mail = findViewById(R.id.etMail);
            pass = findViewById(R.id.etPassSignup);
            rePass = findViewById(R.id.etRePass);
            btnSignup = findViewById(R.id.btnSignup);
            // Assuming there's a progressBar in the layout, if not we can add one or just handle button state
            progressBar = findViewById(R.id.progressBarSignup);

            signupViewModel = new ViewModelProvider(this).get(SignupViewModel.class);

            signupViewModel.getSignupSuccess().observe(this, isSuccess -> {
                if (isSuccess != null && isSuccess) {
                    setLoading(false);
                    Toast.makeText(SignupActivity.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                } else if (isSuccess != null) {
                    setLoading(false);
                }
            });

            signupViewModel.getSignupError().observe(this, error -> {
                if (error != null) {
                    setLoading(false);
                    Toast.makeText(SignupActivity.this, error, Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error initializing page", Toast.LENGTH_SHORT).show();
        }
    }

    private void setLoading(boolean isLoading) {
        if (btnSignup != null) btnSignup.setEnabled(!isLoading);
        if (progressBar != null) progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    public void signup(View view) {
        try {
            String email = mail.getText().toString().trim();
            String password = pass.getText().toString().trim();
            String rePasswd = rePass.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty() || rePasswd.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                mail.setError("Invalid email format");
                return;
            }

            if (password.length() < 6) {
                pass.setError("Password must be at least 6 characters");
                return;
            }

            if (!password.equals(rePasswd)) {
                rePass.setError("Passwords do not match");
                return;
            }

            setLoading(true);
            signupViewModel.signup(email, password);
        } catch (Exception e) {
            e.printStackTrace();
            setLoading(false);
            Toast.makeText(this, "Signup failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void linkpressed(View view) {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}
