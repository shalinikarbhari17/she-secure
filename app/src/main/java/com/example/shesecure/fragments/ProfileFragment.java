package com.example.shesecure.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.example.shesecure.R;
import com.example.shesecure.activitypages.AdminLoginActivity;
import com.example.shesecure.activitypages.EditContactsActivity;
import com.example.shesecure.activitypages.FeedbackActivity;
import com.example.shesecure.activitypages.HelpSupportActivity;
import com.example.shesecure.activitypages.LoginActivity;
import com.example.shesecure.activitypages.PrivacyPolicyActivity;
import com.example.shesecure.activitypages.ProfileActivity;
import com.example.shesecure.activitypages.ViewComplaintsActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        final FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        MaterialCardView profileCard = view.findViewById(R.id.profile_card);
        profileCard.setOnClickListener(v -> {
            if (isAdded() && currentUser != null) {
                Intent profileIntent = new Intent(getActivity(), ProfileActivity.class);
                startActivity(profileIntent);
            } else if (isAdded()) {
                Toast.makeText(getContext(), "You need to be logged in to view your profile.", Toast.LENGTH_SHORT).show();
            }
        });

        MaterialCardView viewComplaintsCard = view.findViewById(R.id.view_complaints_card);
        viewComplaintsCard.setOnClickListener(v -> {
            if (isAdded() && currentUser != null) {
                Intent viewComplaintsIntent = new Intent(getActivity(), ViewComplaintsActivity.class);
                startActivity(viewComplaintsIntent);
            } else if (isAdded()) {
                Toast.makeText(getContext(), "You need to be logged in to view complaints.", Toast.LENGTH_SHORT).show();
            }
        });

        MaterialCardView addEditContactsCard = view.findViewById(R.id.add_edit_contacts_card);
        addEditContactsCard.setOnClickListener(v -> {
            if (isAdded() && currentUser != null) {
                Intent editContactsIntent = new Intent(getActivity(), EditContactsActivity.class);
                startActivity(editContactsIntent);
            } else if (isAdded()) {
                Toast.makeText(getContext(), "You need to be logged in to edit contacts.", Toast.LENGTH_SHORT).show();
            }
        });

        MaterialCardView privacyPolicyCard = view.findViewById(R.id.privacy_policy_card);
        privacyPolicyCard.setOnClickListener(v -> {
            if (isAdded()) {
                Intent privacyPolicyIntent = new Intent(getActivity(), PrivacyPolicyActivity.class);
                startActivity(privacyPolicyIntent);
            }
        });

        MaterialCardView feedbackCard = view.findViewById(R.id.cardFeedback);
        feedbackCard.setOnClickListener(v -> {
            if (isAdded()) {
                Intent feedbackIntent = new Intent(getActivity(), FeedbackActivity.class);
                startActivity(feedbackIntent);
            }
        });

        MaterialCardView helpSupportCard = view.findViewById(R.id.cardHelpSupport);
        helpSupportCard.setOnClickListener(v -> {
            if (isAdded()) {
                Intent helpSupportIntent = new Intent(getActivity(), HelpSupportActivity.class);
                startActivity(helpSupportIntent);
            }
        });

        MaterialCardView adminLoginCard = view.findViewById(R.id.admin_login_card);
        adminLoginCard.setOnClickListener(v -> {
            if (isAdded()) {
                Intent adminLoginIntent = new Intent(getActivity(), AdminLoginActivity.class);
                startActivity(adminLoginIntent);
            }
        });

        MaterialCardView logoutCard = view.findViewById(R.id.logout_card);
        logoutCard.setOnClickListener(v -> {
            if (isAdded()) {
                FirebaseAuth.getInstance().signOut();
                FragmentActivity activity = getActivity();
                if (activity != null) {
                    Intent intent = new Intent(activity, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    activity.finish();
                }
            }
        });
    }
}
