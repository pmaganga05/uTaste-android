package com.example.utaste.ui;

import android.os.Bundle;
import android.view.View;

import com.example.utaste.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.utaste.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();



        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        // cache la barre de navigation si elle existe
        View navView = findViewById(R.id.nav_view);
        if (navView != null) {
            navView.setVisibility(View.GONE);
        }




        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.navigation_home, R.id.navigation_dashboard, R.id.navigation_notifications
        ).build();

        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.navView, navController);

        // IMPORTANT si tu gardes le bouton dans l'Activity :
        // Assure-toi qu'il passe visuellement au-dessus du NavHost (qui peut le recouvrir).
        android.view.View loginBtn = findViewById(R.id.loginButton);
        if (loginBtn != null) loginBtn.bringToFront(); // évite que le fragment recouvre le bouton
    }

    // appelé par android:onClick dans le layout
    public void goLogin(android.view.View v) {
        android.widget.Toast.makeText(this, "goLogin()", android.widget.Toast.LENGTH_SHORT).show();
        startActivity(new android.content.Intent(
                this, com.example.utaste.ui.LoginActivity.class
        ));
    }
}
