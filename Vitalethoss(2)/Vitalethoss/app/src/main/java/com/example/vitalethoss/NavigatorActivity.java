package com.example.vitalethoss;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;


import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NavigatorActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_navigator);

        load(new HomeFragment());

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            Fragment f;

            int id = item.getItemId();
            if (id == R.id.nav_home) {
                f = new HomeFragment();
            } else if (id == R.id.nav_diet) {
                f = new DietFragment();
            } else if (id == R.id.nav_add) {
                f = new CaloriesFragment(); // BIG + button
            } else if (id == R.id.nav_bmi) {
                f = new BmiFragment();
            } else {
                f = new ProfileFragment();
            }

            load(f);
            return true;
        });
    }

    private void load(Fragment f) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, f)
                .commit();
    }
}
