package com.example.vitalethoss;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.Locale;

public class HomeFragment extends Fragment {

    private TextView txtWelcome, txtHeight, txtWeight, txtBMI, txtCaloriesHome;
    private LinearLayout foodContainer;
    // Note: ProgressBar 'progress' removed to fix "Cannot resolve symbol" error

    private FirebaseFirestore db;
    private String uid;
    private ListenerRegistration profileListener, foodListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);

        // View Initialization
        txtWelcome = v.findViewById(R.id.txtWelcome);
        txtHeight = v.findViewById(R.id.txtHeight);
        txtWeight = v.findViewById(R.id.txtWeight);
        txtBMI = v.findViewById(R.id.txtBMI);
        txtCaloriesHome = v.findViewById(R.id.txtCaloriesHome);
        foodContainer = v.findViewById(R.id.foodContainer);

        db = FirebaseFirestore.getInstance();

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

            // Professional Header Logic
            String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
            if (email != null && email.contains("@")) {
                String name = email.substring(0, email.indexOf("@")).toUpperCase();
                txtWelcome.setText("USER: " + name);
            }
            refreshHome();
        }
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshHome();
    }

    private void refreshHome() {
        if (profileListener != null) profileListener.remove();
        if (foodListener != null) foodListener.remove();
        listenProfile();
        listenFoods();
    }

    private void listenProfile() {
        profileListener = db.collection("users").document(uid).addSnapshotListener((value, error) -> {
            if (value == null || !value.exists()) return;

            Double hCm = getDoubleSafe(value, "height");
            Double wKg = getDoubleSafe(value, "weight");

            txtHeight.setText(hCm != null ? String.format(Locale.US, "Height: %.1f cm", hCm) : "Height: --");
            txtWeight.setText(wKg != null ? String.format(Locale.US, "Weight: %.1f kg", wKg) : "Weight: --");

            // SCIENTIFIC BMI FIX: Prevents 100x multiplication error
            if (hCm != null && wKg != null && hCm > 0) {
                double heightM = hCm / 100.0;
                double bmi = wKg / (heightM * heightM);
                txtBMI.setText(String.format(Locale.US, "%.1f", bmi));
            } else {
                txtBMI.setText("--");
            }

            Long intake = getLong(value, "todayCalories");
            Long goal = getLong(value, "dailyGoal");
            txtCaloriesHome.setText(String.format(Locale.US, "%d / %d kcal", intake, goal));
        });
    }

    private void listenFoods() {
        foodListener = db.collection("users").document(uid).collection("foods")
                .orderBy("time", Query.Direction.DESCENDING).addSnapshotListener((snap, e) -> {
                    if (snap == null) return;
                    foodContainer.removeAllViews();

                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        TextView tv = new TextView(getContext());
                        String foodName = doc.getString("name");
                        Long grams = getLong(doc, "grams");

                        tv.setText(String.format(Locale.US, "• %s (%dg)", foodName, grams));
                        tv.setTextSize(15);
                        tv.setPadding(0, 8, 0, 8);
                        foodContainer.addView(tv);
                    }
                });
    }

    // Biometric Data Parsing Helpers
    private Double getDoubleSafe(DocumentSnapshot doc, String f) {
        Object o = doc.get(f);
        if (o == null) return null;
        try {
            if (o instanceof Number) return ((Number) o).doubleValue();
            return Double.parseDouble(o.toString());
        } catch (Exception e) { return null; }
    }

    private Long getLong(DocumentSnapshot doc, String f) {
        Object o = doc.get(f);
        if (o == null) return 0L;
        try {
            if (o instanceof Number) return ((Number) o).longValue();
            return Long.parseLong(o.toString());
        } catch (Exception e) { return 0L; }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (profileListener != null) profileListener.remove();
        if (foodListener != null) foodListener.remove();
    }
}