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
import com.example.shesecure.viewmodels.LoginViewModel;

public class LoginActivity extends AppCompatActivity {

    private EditText etMail, etPass;
    private LoginViewModel loginViewModel;
    private ProgressBar progressBar;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_login);

            etMail = findViewById(R.id.etMailLogin);
            etPass = findViewById(R.id.etPass);
            btnLogin = findViewById(R.id.btnLogin);
            progressBar = findViewById(R.id.progressBarLogin); // Assuming it exists or will be added

            loginViewModel = new ViewModelProvider(this).get(LoginViewModel.class);

            loginViewModel.getLoginSuccess().observe(this, isSuccess -> {
                setLoading(false);
                if (isSuccess != null && isSuccess) {
                    Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, MainpageActivity.class);
                    startActivity(intent);
                    finish();
                } else if (isSuccess != null) {
                    Toast.makeText(LoginActivity.this, "Authentication failed. Please check your credentials.",
                            Toast.LENGTH_SHORT).show();
                }
            });

            if (loginViewModel.getCurrentUser() != null) {
                Intent intent = new Intent(LoginActivity.this, MainpageActivity.class);
                startActivity(intent);
                finish();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error initializing Login", Toast.LENGTH_SHORT).show();
        }
    }

    private void setLoading(boolean isLoading) {
        if (btnLogin != null) btnLogin.setEnabled(!isLoading);
        if (progressBar != null) progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    public void login(View view) {
        try {
            String email = etMail.getText().toString().trim();
            String password = etPass.getText().toString().trim();

            if (email.isEmpty()) {
                etMail.setError("Email is required");
                return;
            }
            if (password.isEmpty()) {
                etPass.setError("Password is required");
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etMail.setError("Invalid email format");
                return;
            }

            setLoading(true);
            loginViewModel.login(email, password);
        } catch (Exception e) {
            e.printStackTrace();
            setLoading(false);
            Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void linkpressed(View view) {
        Intent intent = new Intent(this, SignupActivity.class);
        startActivity(intent);
        finish();
    }
}
