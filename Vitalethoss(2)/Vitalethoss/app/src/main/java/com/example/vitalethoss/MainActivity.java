package com.example.vitalethoss;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.Source;

public class MainActivity extends AppCompatActivity {

    EditText email, password;
    Button login, register;
    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        FirebaseApp.initializeApp(this);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // disable cache (prevents stale data)
        FirebaseFirestoreSettings settings =
                new FirebaseFirestoreSettings.Builder()
                        .setPersistenceEnabled(false)
                        .build();
        db.setFirestoreSettings(settings);

        email = findViewById(R.id.etEmail);
        password = findViewById(R.id.etPassword);
        login = findViewById(R.id.btnLogin);
        register = findViewById(R.id.btnRegister);

        scheduleMidnightReset();

        login.setOnClickListener(v -> {

            String emailTxt = email.getText().toString().trim();
            String passTxt = password.getText().toString().trim();

            if (emailTxt.isEmpty() || passTxt.isEmpty()) {
                Toast.makeText(this, "Email and password required", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.signInWithEmailAndPassword(emailTxt, passTxt)
                    .addOnSuccessListener(result -> {

                        if (auth.getCurrentUser() == null) return;

                        String uid = auth.getCurrentUser().getUid();

                        db.collection("users")
                                .document(uid)
                                .get(Source.SERVER)
                                .addOnSuccessListener(doc -> {
                                    if (doc.exists() && doc.contains("height")) {
                                        startActivity(new Intent(this, NavigatorActivity.class));
                                    } else {
                                        startActivity(new Intent(this, FirstSetupActivity.class));
                                    }
                                    finish();
                                });
                    })

                    // 🔥 REAL ERROR HANDLING
                    .addOnFailureListener(e -> {

                        String msg;

                        if (e instanceof com.google.firebase.auth.FirebaseAuthInvalidUserException) {
                            msg = "Email not registered";

                        } else if (e instanceof com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) {

                            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("password"))
                                msg = "Wrong password";
                            else
                                msg = "Wrong credentials";

                        } else {
                            msg = "Login failed: " + e.getMessage();
                        }

                        Toast.makeText(MainActivity.this, msg, Toast.LENGTH_LONG).show();
                    });
        });


        register.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
    }

    // REAL MIDNIGHT RESET
    private void scheduleMidnightReset() {

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 5);

        long now = System.currentTimeMillis();
        long delay = calendar.getTimeInMillis() - now;
        if (delay < 0) delay += 24 * 60 * 60 * 1000;

        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(
                        MidnightResetWorker.class,
                        1, TimeUnit.DAYS)
                        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                        .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "midnight_reset",
                ExistingPeriodicWorkPolicy.REPLACE,
                request);
    }
}
