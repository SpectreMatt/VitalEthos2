package com.example.vitalethoss;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class DietFragment extends Fragment {

    TextView txtBodyStatus, txtDietPlan, txtTimeline;
    EditText etTargetWeight;
    Button btnGenerate, btnApplyGoal;

    FirebaseFirestore db;
    String uid;

    double height = 0, weight = 0, bmi = 0;
    int caloriesGoal = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_diet, container, false);

        txtBodyStatus = v.findViewById(R.id.txtBodyStatus);
        txtDietPlan = v.findViewById(R.id.txtDietPlan);
        txtTimeline = v.findViewById(R.id.txtTimeline);
        etTargetWeight = v.findViewById(R.id.etTargetWeight);
        btnGenerate = v.findViewById(R.id.btnGenerate);
        btnApplyGoal = v.findViewById(R.id.btnApplyGoal);

        db = FirebaseFirestore.getInstance();

        if (FirebaseAuth.getInstance().getCurrentUser() == null)
            return v;

        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        loadUserData();

        btnGenerate.setOnClickListener(view -> generateDiet());
        btnApplyGoal.setOnClickListener(view -> applyGoal());

        return v;
    }

    // 🔥 SAFE NUMBER READER (handles Long, Double, String)
    private double getNumber(DocumentSnapshot doc, String field) {
        Object val = doc.get(field);
        if (val == null) return 0;

        if (val instanceof Long) return ((Long) val).doubleValue();
        if (val instanceof Double) return (Double) val;

        try { return Double.parseDouble(val.toString()); }
        catch (Exception e) { return 0; }
    }

    private void loadUserData() {

        db.collection("users").document(uid).get().addOnSuccessListener(doc -> {

            if (doc == null || !doc.exists()) return;

            height = getNumber(doc, "height") / 100.0; // stored cm
            weight = getNumber(doc, "weight");

            if (height <= 0 || weight <= 0) {
                txtBodyStatus.setText("Profile incomplete");
                return;
            }

            bmi = weight / (height * height);

            txtBodyStatus.setText(
                    "Current BMI: " + String.format("%.1f", bmi) +
                            "   Weight: " + String.format("%.1f", weight) + "kg"
            );
        });
    }

    private void generateDiet() {

        String targetStr = etTargetWeight.getText().toString().trim();

        if (TextUtils.isEmpty(targetStr)) {
            etTargetWeight.setError("Enter target weight");
            return;
        }

        double target = Double.parseDouble(targetStr);

        if (target < 35) {
            if (isAdded())
                Toast.makeText(requireContext(),"Unsafe target weight",Toast.LENGTH_LONG).show();
            return;
        }

        double diff = Math.abs(weight - target);

        if (diff < 1) {
            if (isAdded())
                Toast.makeText(requireContext(),"Already near that weight",Toast.LENGTH_LONG).show();
            return;
        }

        double weeks = diff / 0.5;
        double months = weeks / 4.345;

        double maintenance = weight * 30;

        if (target < weight)
            caloriesGoal = (int)(maintenance - 500);
        else
            caloriesGoal = (int)(maintenance + 400);

        txtTimeline.setText(
                "Estimated time: " + (int)weeks +
                        " weeks (" + String.format("%.1f", months) + " months)"
        );

        String diet =
                "Daily Calories Goal: " + caloriesGoal + " kcal\n\n" +
                        "Breakfast: Oatmeal + Eggs\n" +
                        "Lunch: Chicken + Rice + Veggies\n" +
                        "Snack: Fruit + Nuts\n" +
                        "Dinner: Fish + Salad\n\n" +
                        "Target Weight: " + target + " kg";

        txtDietPlan.setText(diet);
    }

    private void applyGoal() {

        if (caloriesGoal == 0) {
            if (isAdded())
                Toast.makeText(requireContext(),"Generate diet first",Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String,Object> map = new HashMap<>();
        map.put("dailyGoal", (long) caloriesGoal); // 🔥 STORE AS NUMBER

        db.collection("users").document(uid).update(map)
                .addOnSuccessListener(unused -> {
                    if (isAdded())
                        Toast.makeText(requireContext(),"Daily goal applied!",Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    if (isAdded())
                        Toast.makeText(requireContext(),"Failed: "+e.getMessage(),Toast.LENGTH_LONG).show();
                });
    }
}
