package com.sih.touristsafety;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.sih.touristsafety.ui.DashboardFragment;
import com.sih.touristsafety.ui.SimulatorFragment;
import com.sih.touristsafety.ui.TouristFragment;

public class MainActivity extends AppCompatActivity {

    private TouristFragment touristFragment;
    private SimulatorFragment simulatorFragment;
    private DashboardFragment dashboardFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        touristFragment = new TouristFragment();
        simulatorFragment = new SimulatorFragment();
        dashboardFragment = new DashboardFragment();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // Load default fragment
        loadFragment(touristFragment);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.navigation_tourist) {
                loadFragment(touristFragment);
                return true;
            } else if (id == R.id.navigation_simulator) {
                loadFragment(simulatorFragment);
                return true;
            } else if (id == R.id.navigation_dashboard) {
                loadFragment(dashboardFragment);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
