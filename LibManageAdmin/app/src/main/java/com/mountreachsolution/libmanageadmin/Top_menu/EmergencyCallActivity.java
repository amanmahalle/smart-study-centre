package com.mountreachsolution.libmanageadmin.Top_menu;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.mountreachsolution.libmanageadmin.R;

public class EmergencyCallActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_call);

        MaterialToolbar toolbar = findViewById(R.id.toolbarEmergency);

        findViewById(R.id.tvPolice).setOnClickListener(v -> callNumber("100"));
        findViewById(R.id.tvAmbulance).setOnClickListener(v -> callNumber("108"));
        findViewById(R.id.tvHospital).setOnClickListener(v -> callNumber("1109"));
    }

    private void callNumber(String number) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + number));
        startActivity(intent);
    }
}