package com.mountreachsolution.libmanageadmin.Top_menu;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.mountreachsolution.libmanageadmin.HomePage;
import com.mountreachsolution.libmanageadmin.R;
import com.mountreachsolution.libmanageadmin.common.Urls;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class addMemberhip extends AppCompatActivity {
    // Member Variables
    TextInputEditText etMemberName, etDuration, etDescription, etAmount;
    MaterialButton btnAddMembership;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_memberhip);


        // Initialize Views
        etMemberName = findViewById(R.id.etMemberName);
        etDuration = findViewById(R.id.etDuration);
        etDescription = findViewById(R.id.etDescription);
        etAmount = findViewById(R.id.etAmount);
        btnAddMembership = findViewById(R.id.btnAddMembership);

        // Button Click Listener
        btnAddMembership.setOnClickListener(v -> validateAndAddMembership());

    }

    private void validateAndAddMembership() {
        String name = etMemberName.getText().toString().trim();
        String duration = etDuration.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String amount = etAmount.getText().toString().trim();

        if (name.isEmpty()) {
            etMemberName.setError("Please enter member name");
            etMemberName.requestFocus();
            return;
        }

        if (duration.isEmpty()) {
            etDuration.setError("Please enter duration in months");
            etDuration.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            etDescription.setError("Please enter description");
            etDescription.requestFocus();
            return;
        }

        if (amount.isEmpty()) {
            etAmount.setError("Please enter amount");
            etAmount.requestFocus();
            return;
        }

        // Optional: Check if duration is a valid number
        int months;
        try {
            months = Integer.parseInt(duration);
            if (months <= 0) {
                etDuration.setError("Duration must be greater than 0");
                etDuration.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etDuration.setError("Invalid number");
            etDuration.requestFocus();
            return;
        }

        // Optional: Check if amount is valid
        try {
            double amt = Double.parseDouble(amount);
            if (amt <= 0) {
                etAmount.setError("Amount must be greater than 0");
                etAmount.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("Invalid amount");
            etAmount.requestFocus();
            return;
        }

        // If all validations pass, call AddMem
        insertMembership(name, duration, description, amount);
    }


    public void insertMembership(String name, String duration, String dis, String amount) {


        StringRequest stringRequest = new StringRequest(Request.Method.POST, Urls.addMem,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Handle response from server
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            int success = jsonObject.getInt("success");
                            String message = jsonObject.getString("message");

                            if (success == 1) {
                                Toast.makeText(addMemberhip.this, "Success: " + message, Toast.LENGTH_LONG).show();
                                Intent i = new Intent(addMemberhip.this, HomePage.class);
                                startActivity(i);
                            } else {
                                Toast.makeText(addMemberhip.this, "Error: " + message, Toast.LENGTH_LONG).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(addMemberhip.this, "Parsing Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(addMemberhip.this, "Volley Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                // Send POST parameters
                Map<String, String> params = new HashMap<>();
                params.put("name", name);
                params.put("duration", duration);
                params.put("dis", dis);
                params.put("amount", amount);
                return params;
            }
        };

        // Add request to Volley queue
        RequestQueue requestQueue = Volley.newRequestQueue(addMemberhip.this);
        requestQueue.add(stringRequest);
    }
}