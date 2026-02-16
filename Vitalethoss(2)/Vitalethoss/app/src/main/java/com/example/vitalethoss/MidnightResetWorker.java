package com.example.vitalethoss;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MidnightResetWorker extends Worker {

    public MidnightResetWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null)
            return Result.success();

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        Map<String, Object> reset = new HashMap<>();
        reset.put("todayCalories", 0);

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .update(reset);

        return Result.success();
    }
}
