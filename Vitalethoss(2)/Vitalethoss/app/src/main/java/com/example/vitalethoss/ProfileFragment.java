package com.example.vitalethoss;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private TextInputEditText etHeight, etWeight, etAge, etGender, etPassword;
    private MaterialButton btnSaveProfile, btnChangePassword;
    private TextView btnLogout; // Changed to TextView to match your earlier XML
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String uid;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() != null) {
            uid = mAuth.getCurrentUser().getUid();
        }

        // Bind Views
        etHeight = v.findViewById(R.id.etHeight);
        etWeight = v.findViewById(R.id.etWeight);
        etAge = v.findViewById(R.id.etAge);
        etGender = v.findViewById(R.id.etGender);
        etPassword = v.findViewById(R.id.etPassword);
        btnSaveProfile = v.findViewById(R.id.btnSaveProfile);
        btnChangePassword = v.findViewById(R.id.btnChangePassword);

        // CRITICAL FIX: Initialize btnLogout before setting listener
        btnLogout = v.findViewById(R.id.btnLogout);

        loadUserData();

        btnSaveProfile.setOnClickListener(view -> saveBiometrics());

        btnChangePassword.setOnClickListener(view -> {
            String newPass = etPassword.getText().toString().trim();
            if (newPass.length() < 6) {
                Toast.makeText(getContext(), "Minimum 6 characters required", Toast.LENGTH_SHORT).show();
            } else if (mAuth.getCurrentUser() != null) {
                mAuth.getCurrentUser().updatePassword(newPass)
                        .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Security Credentials Updated", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(getContext(), "Re-authentication required", Toast.LENGTH_SHORT).show());
            }
        });

        // This will no longer crash because btnLogout is initialized above
        if (btnLogout != null) {
            btnLogout.setOnClickListener(view -> {
                mAuth.signOut();
                if (getActivity() != null) getActivity().finish();
            });
        }

        return v;
    }

    private void loadUserData() {
        if (uid == null) return;
        db.collection("users").document(uid).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                DocumentSnapshot doc = task.getResult();
                if (doc.exists()) {
                    // Using String.valueOf() to safely display numeric biometric data
                    etHeight.setText(doc.get("height") != null ? String.valueOf(doc.get("height")) : "");
                    etWeight.setText(doc.get("weight") != null ? String.valueOf(doc.get("weight")) : "");
                    etAge.setText(doc.get("age") != null ? String.valueOf(doc.get("age")) : "");
                    etGender.setText(doc.getString("gender"));
                }
            }
        });
    }

    private void saveBiometrics() {
        try {
            // Parsing as numeric types to maintain scientific data integrity
            double h = Double.parseDouble(etHeight.getText().toString());
            double w = Double.parseDouble(etWeight.getText().toString());
            int age = Integer.parseInt(etAge.getText().toString());
            String gender = etGender.getText().toString();

            Map<String, Object> userUpdate = new HashMap<>();
            userUpdate.put("height", h);
            userUpdate.put("weight", w);
            userUpdate.put("age", age);
            userUpdate.put("gender", gender);

            db.collection("users").document(uid).update(userUpdate)
                    .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Biometrics Synchronized", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Synchronization Error", Toast.LENGTH_SHORT).show());

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Enter valid numeric biometric values", Toast.LENGTH_SHORT).show();
        }
    }
}