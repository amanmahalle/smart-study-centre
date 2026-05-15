package com.mountreachsolution.libmanageadmin;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mountreachsolution.libmanageadmin.common.Urls;

import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;

public class ForgotPasswordActivity extends AppCompatActivity {
    EditText emailInput, newPassword;
    AppCompatButton updatePassword;
    ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        // Initialize
        emailInput = findViewById(R.id.emailInput);
        newPassword = findViewById(R.id.newPassword);
        updatePassword = findViewById(R.id.updatePassword);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Updating Password...");
        progressDialog.setCancelable(false);

        // Button Click
        updatePassword.setOnClickListener(v -> validateInputs());

    }
    // Validate inputs
    private void validateInputs() {
        String email = emailInput.getText().toString().trim();
        String pass = newPassword.getText().toString().trim();

        if (email.isEmpty()) {
            Toast.makeText(this, "Please enter Email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pass.isEmpty()) {
            Toast.makeText(this, "Please enter New Password", Toast.LENGTH_SHORT).show();
            return;
        }

        // If both filled → start progress & call update method
        progressDialog.show();
        updatePassword(email, pass);
    }
    // Your method to update password
    private void updatePassword(String email, String newPassword) {

        progressDialog = new ProgressDialog(ForgotPasswordActivity.this);
        progressDialog.setMessage("Updating Password...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        RequestParams params = new RequestParams();
        params.put("email", email);
        params.put("password", newPassword);

        AsyncHttpClient client = new AsyncHttpClient();
        client.post(Urls.updatepassword, params, new JsonHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                super.onSuccess(statusCode, headers, response);
                progressDialog.dismiss();

                try {
                    int success = response.getInt("success");
                    String message = response.getString("message");

                    Toast.makeText(ForgotPasswordActivity.this, message, Toast.LENGTH_LONG).show();

                    if (success == 1) {
                        // Password updated successfully
                        Intent i = new Intent(ForgotPasswordActivity.this,LoginPage.class);
                        startActivity(i);
                        finish();  // close activity
                    }

                } catch (Exception e) {
                    Toast.makeText(ForgotPasswordActivity.this,
                            "JSON Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                progressDialog.dismiss();

                String errorMessage = "Update Failed: ";
                if (throwable != null) {
                    errorMessage += throwable.getMessage();
                } else {
                    errorMessage += "Status Code: " + statusCode;
                }

                Toast.makeText(ForgotPasswordActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                progressDialog.dismiss();
                Toast.makeText(ForgotPasswordActivity.this,
                        "Network Error: " + throwable.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }


  
}