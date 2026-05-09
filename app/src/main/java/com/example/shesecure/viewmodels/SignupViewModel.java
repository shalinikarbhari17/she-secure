package com.example.shesecure.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;

public class SignupViewModel extends AndroidViewModel {

    private final FirebaseAuth mAuth;
    private final MutableLiveData<Boolean> signupSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> signupError = new MutableLiveData<>();

    public SignupViewModel(Application application) {
        super(application);
        mAuth = FirebaseAuth.getInstance();
    }

    public LiveData<Boolean> getSignupSuccess() {
        return signupSuccess;
    }

    public LiveData<String> getSignupError() {
        return signupError;
    }

    public void signup(String email, String password) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        signupSuccess.setValue(true);
                    } else {
                        if (task.getException() instanceof FirebaseAuthException) {
                            String errorCode = ((FirebaseAuthException) task.getException()).getErrorCode();
                            switch (errorCode) {
                                case "ERROR_INVALID_EMAIL":
                                    signupError.setValue("Invalid email format.");
                                    break;
                                case "ERROR_EMAIL_ALREADY_IN_USE":
                                    signupError.setValue("Email already exists.");
                                    break;
                                case "ERROR_WEAK_PASSWORD":
                                    signupError.setValue("Password is too weak.");
                                    break;
                                default:
                                    signupError.setValue("Authentication failed: " + task.getException().getMessage());
                                    break;
                            }
                        } else {
                            signupError.setValue("Authentication failed: " + task.getException().getMessage());
                        }
                        signupSuccess.setValue(false);
                    }
                });
    }
}
