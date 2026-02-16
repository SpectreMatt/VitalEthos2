package com.example.vitalethoss;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.splash_logo);
        TextView tagline = findViewById(R.id.splash_tagline);


        tagline.setAlpha(0f);
        tagline.setTranslationY(30f);


        tagline.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(1200)
                .setStartDelay(800)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();

        startHeartbeat(logo);


        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 3500);
    }

    private void startHeartbeat(ImageView img) {

        ObjectAnimator pulseX = ObjectAnimator.ofFloat(img, "scaleX", 1f, 1.15f, 1f, 1.15f, 1f);

        ObjectAnimator pulseY = ObjectAnimator.ofFloat(img, "scaleY", 1f, 1.15f, 1f, 1.15f, 1f);

        AnimatorSet beat = new AnimatorSet();
        beat.playTogether(pulseX, pulseY);
        beat.setDuration(1200);
        beat.setInterpolator(new AccelerateDecelerateInterpolator());


        beat.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                super.onAnimationEnd(animation);

                new Handler().postDelayed(beat::start, 400);
            }
        });

        beat.start();
    }
}