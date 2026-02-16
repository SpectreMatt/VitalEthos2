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
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CaloriesFragment extends Fragment {

    EditText etFoodName, etGrams;
    TextView txtCaloriesResult, txtFoodStatus;
    Button btnCalculate, btnAddIntake;

    Map<String, Double> foodDB = new HashMap<>();
    FirebaseFirestore db;
    String uid = null;

    long lastCalories = 0;
    String lastFood = "";
    long lastGrams = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_calories, container, false);

        etFoodName = v.findViewById(R.id.etFoodName);
        etGrams = v.findViewById(R.id.etGrams);
        txtCaloriesResult = v.findViewById(R.id.txtCaloriesResult);
        txtFoodStatus = v.findViewById(R.id.txtFoodStatus);
        btnCalculate = v.findViewById(R.id.btnCalculateCalories);
        btnAddIntake = v.findViewById(R.id.btnAddIntake);

        db = FirebaseFirestore.getInstance();

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }

        loadFoodDB();

        btnCalculate.setOnClickListener(view -> calculateCalories());
        btnAddIntake.setOnClickListener(view -> addCaloriesToHome());

        return v;
    }

    private void loadFoodDB() {
        foodDB.put("rice", 1.30);
        foodDB.put("chicken", 1.65);
        foodDB.put("beef", 2.50);
        foodDB.put("fish", 2.00);
        foodDB.put("vegetables", 0.50);
        foodDB.put("burger", 2.95);
        foodDB.put("fries", 3.12);
        foodDB.put("juice", 0.45);
        foodDB.put("coffee", 0.02);
        foodDB.put("tea", 0.01);
    }

    private void calculateCalories() {

        String food = etFoodName.getText().toString().trim().toLowerCase(Locale.ROOT);
        String gramsStr = etGrams.getText().toString().trim();

        if (TextUtils.isEmpty(food) || TextUtils.isEmpty(gramsStr)) {
            txtFoodStatus.setText("Please enter food and grams");
            return;
        }

        if (!foodDB.containsKey(food)) {
            txtFoodStatus.setText("Food not recognized");
            return;
        }

        lastGrams = Long.parseLong(gramsStr);
        lastFood = food;
        lastCalories = Math.round(lastGrams * foodDB.get(food));

        txtCaloriesResult.setText(lastCalories + " kcal");
        txtFoodStatus.setText("Food accepted ✔");
    }

    private void addCaloriesToHome() {

        if (uid == null) {
            txtFoodStatus.setText("User not logged in");
            return;
        }

        if (lastCalories <= 0) {
            txtFoodStatus.setText("Calculate first");
            return;
        }

        Map<String, Object> food = new HashMap<>();
        food.put("name", lastFood);
        food.put("grams", lastGrams);
        food.put("calories", lastCalories);
        food.put("time", FieldValue.serverTimestamp());

        db.collection("users")
                .document(uid)
                .collection("foods")
                .add(food)
                .addOnSuccessListener(doc -> {

                    db.collection("users")
                            .document(uid)
                            .update("todayCalories", FieldValue.increment(lastCalories));

                    txtFoodStatus.setText("Added to home 🔥");

                })
                .addOnFailureListener(e ->
                        txtFoodStatus.setText("Failed: " + e.getMessage()));
    }
}
