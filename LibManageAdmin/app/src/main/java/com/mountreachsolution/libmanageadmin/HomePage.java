package com.mountreachsolution.libmanageadmin;

import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.Window;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.mountreachsolution.libmanageadmin.Fragment.HomeFragment;
import com.mountreachsolution.libmanageadmin.Fragment.NewAdmission;
import com.mountreachsolution.libmanageadmin.Fragment.Profil;
import com.mountreachsolution.libmanageadmin.common.NetworkChangeListner;

public class HomePage extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener {
    NetworkChangeListner networkChangeListner = new NetworkChangeListner();
    BottomNavigationView bottomNavigationView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_page);
        Window window = getWindow();
        getWindow().setNavigationBarColor(ContextCompat.getColor(HomePage.this,R.color.white));
        bottomNavigationView = findViewById(R.id.bottomnevigatiomuserhome);
        bottomNavigationView.setOnNavigationItemSelectedListener(this);

        bottomNavigationView.setSelectedItemId(R.id.btHome);


    }
    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter intentFilter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkChangeListner,intentFilter);
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(networkChangeListner);
    }

    HomeFragment homeFragment = new HomeFragment();
    NewAdmission newAdmission = new NewAdmission();
    Profil profil = new Profil();
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.btHome){
            getSupportFragmentManager().beginTransaction().replace(R.id.FrameLayoutuserhome,homeFragment).commit();
        }else if(item.getItemId()==R.id.btAdd){
            getSupportFragmentManager().beginTransaction().replace(R.id.FrameLayoutuserhome,newAdmission).commit();
        }else if(item.getItemId()==R.id.btProfil){
            getSupportFragmentManager().beginTransaction().replace(R.id.FrameLayoutuserhome,profil).commit();
        }
        return true;
    }
}