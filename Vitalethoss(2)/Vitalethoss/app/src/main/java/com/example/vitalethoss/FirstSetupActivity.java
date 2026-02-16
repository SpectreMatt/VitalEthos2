package com.example.vitalethoss;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;

public class FirstSetupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_first_setup);

        EditText h = findViewById(R.id.etHeight);
        EditText w = findViewById(R.id.etWeight);
        EditText a = findViewById(R.id.etAge);
        Spinner gender = findViewById(R.id.spGender);
        Spinner goal = findViewById(R.id.spGoal);
        Button btn = findViewById(R.id.btnSave);

        gender.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Male", "Female"}));

        goal.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Lose Weight", "Maintain", "Gain Weight"}));

        btn.setOnClickListener(v -> {

            double heightCm = Double.parseDouble(h.getText().toString()); // NO DIVIDE
            double weightKg = Double.parseDouble(w.getText().toString());
            int age = Integer.parseInt(a.getText().toString());

            // convert ONLY for BMI
            double heightM = heightCm / 100.0;
            double bmi = weightKg / (heightM * heightM);

            String uid = FirebaseAuth.getInstance().getUid();

            HashMap<String, Object> data = new HashMap<>();
            data.put("height", heightCm);   // ALWAYS CM
            data.put("weight", weightKg);
            data.put("age", age);
            data.put("gender", gender.getSelectedItem().toString());
            data.put("goal", goal.getSelectedItem().toString());
            data.put("bmi", bmi);
            data.put("todayCalories", 0);
            data.put("dailyGoal", 2300);

            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .set(data)
                    .addOnSuccessListener(s -> {
                        startActivity(new Intent(this, NavigatorActivity.class));
                        finish();
                    });
        });
    }
}
