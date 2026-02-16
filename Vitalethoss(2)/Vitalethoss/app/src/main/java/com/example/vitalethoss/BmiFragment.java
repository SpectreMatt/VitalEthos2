package com.example.vitalethoss;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class BmiFragment extends Fragment {

    EditText etHeight, etWeight, etAge, etGender;
    Button btnCalculate;
    TextView txtBMI, txtClass;
    ImageView bmiLogo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_bmi, container, false);

        // Initialize Views
        bmiLogo = v.findViewById(R.id.bmi_logo);
        etHeight = v.findViewById(R.id.etHeight);
        etWeight = v.findViewById(R.id.etWeight);
        etAge = v.findViewById(R.id.etAge);
        etGender = v.findViewById(R.id.etGender);
        btnCalculate = v.findViewById(R.id.btnCalculate);
        txtBMI = v.findViewById(R.id.txtBMI);
        txtClass = v.findViewById(R.id.txtClass);

        // Start the continuous heartbeat animation
        startHeartbeat(bmiLogo);

        btnCalculate.setOnClickListener(view -> calculate());

        return v;
    }

    private void startHeartbeat(View img) {
        // Creates the "Lub-Dub" double beat effect
        ObjectAnimator pulseX = ObjectAnimator.ofFloat(img, "scaleX", 1f, 1.12f, 1f, 1.12f, 1f);
        ObjectAnimator pulseY = ObjectAnimator.ofFloat(img, "scaleY", 1f, 1.12f, 1f, 1.12f, 1f);

        AnimatorSet beat = new AnimatorSet();
        beat.playTogether(pulseX, pulseY);
        beat.setDuration(1000); // 1 second for the double-beat
        beat.setInterpolator(new AccelerateDecelerateInterpolator());

        beat.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                // Pause for 500ms between beats (Diastole)
                new Handler().postDelayed(beat::start, 500);
            }
        });

        beat.start();
    }

    private void calculate() {
        String hStr = etHeight.getText().toString().trim();
        String wStr = etWeight.getText().toString().trim();

        if (TextUtils.isEmpty(hStr) || TextUtils.isEmpty(wStr)) {
            txtBMI.setText("BMI: --");
            txtClass.setText("AWAITING DATA");
            txtClass.setTextColor(Color.GRAY);
            return;
        }

        try {
            double h = Double.parseDouble(hStr) / 100.0;
            double w = Double.parseDouble(wStr);

            if (h <= 0 || w <= 0) return; // Prevent division by zero

            double bmi = w / (h * h);
            txtBMI.setText("BMI: " + String.format("%.2f", bmi));

            String category = getCategory(bmi);
            txtClass.setText(category);

            // Scientific Color Feedback
            updateStatusColor(category);

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid Input", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateStatusColor(String category) {
        switch (category) {
            case "Normal":
                txtClass.setTextColor(Color.parseColor("#FFFF00")); // Vital Ethoss Yellow
                break;
            case "Underweight":
            case "Overweight":
                txtClass.setTextColor(Color.parseColor("#FFA500")); // Orange warning
                break;
            default:
                txtClass.setTextColor(Color.RED); // Critical Obese levels
                break;
        }
    }

    private String getCategory(double bmi) {
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25) return "Normal";
        if (bmi < 30) return "Overweight";
        if (bmi < 35) return "Obese Class I";
        if (bmi < 40) return "Obese Class II";
        return "Obese Class III";
    }
}