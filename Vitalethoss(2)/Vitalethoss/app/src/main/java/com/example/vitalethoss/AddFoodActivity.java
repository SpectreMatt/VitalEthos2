package com.example.vitalethoss;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AddFoodActivity extends AppCompatActivity {

    EditText etName, etGrams, etCalories;
    Button btnSave, btnCalculate;

    FirebaseFirestore db;
    String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_food);


        etName = findViewById(R.id.etFoodName);
        etGrams = findViewById(R.id.etGrams);
        btnSave = findViewById(R.id.btnSaveFood);
        btnCalculate = findViewById(R.id.btnCalculate); // Bind the calculation button

        db = FirebaseFirestore.getInstance();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }

        // Logic for calculating energy based on input
        btnCalculate.setOnClickListener(v -> calculateEnergy());

        btnSave.setOnClickListener(v -> saveFood());
    }

    private void calculateEnergy() {
        String gramsStr = etGrams.getText().toString().trim();
        if (gramsStr.isEmpty()) {
            etGrams.setError("Enter grams first");
            return;
        }

        try {
            double grams = Double.parseDouble(gramsStr);

            double calculatedKcal = grams * 4.0;
            etCalories.setText(String.valueOf(calculatedKcal));
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveFood() {
        String name = etName.getText().toString().trim();
        String gramsStr = etGrams.getText().toString().trim();
        String calStr = etCalories.getText().toString().trim();

        if (name.isEmpty() || gramsStr.isEmpty() || calStr.isEmpty()) {
            Toast.makeText(this, "Please fill and calculate all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double grams = Double.parseDouble(gramsStr);
        double calories = Double.parseDouble(calStr);

        Map<String, Object> food = new HashMap<>();
        food.put("name", name);
        food.put("grams", grams);
        food.put("calories", calories);
        food.put("time", System.currentTimeMillis());

        db.collection("users")
                .document(uid)
                .collection("foods")
                .add(food)
                .addOnSuccessListener(doc -> updateDailyCalories(calories))
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void updateDailyCalories(double addedCalories) {
        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    Double current = snapshot.getDouble("todayCalories");
                    if (current == null) current = 0.0;

                    double newTotal = current + addedCalories;

                    db.collection("users")
                            .document(uid)
                            .update("todayCalories", newTotal)
                            .addOnSuccessListener(a -> {
                                Toast.makeText(this, "Nutrition Saved!", Toast.LENGTH_SHORT).show();
                                finish();
                            });
                });
    }
}