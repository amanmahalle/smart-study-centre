package com.mountreachsolution.libmanageadmin;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mountreachsolution.libmanageadmin.common.Urls;

import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;

public class RegisterActivity extends AppCompatActivity {
    EditText fullNameInput, addressInput, emailInput, phoneInput, passwordInput, confirmPasswordInput;
    AppCompatButton registerButton;
    TextView alreadyLogin;
    ProgressDialog  progressDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);


        // ---- FIND VIEWS ----
        fullNameInput = findViewById(R.id.fullNameInput);
        addressInput = findViewById(R.id.addressInput);
        emailInput = findViewById(R.id.emailInput);
        phoneInput = findViewById(R.id.phoneInput);
        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        registerButton = findViewById(R.id.registerButton);
        alreadyLogin = findViewById(R.id.alreadyLogin);


        // ---- REGISTER BUTTON CLICK ----
        registerButton.setOnClickListener(v -> {

            String fullName = fullNameInput.getText().toString().trim();
            String address = addressInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String phone = phoneInput.getText().toString().trim();
            String pass = passwordInput.getText().toString().trim();
            String cpass = confirmPasswordInput.getText().toString().trim();

            // Empty check
            if (fullName.isEmpty() || address.isEmpty() || email.isEmpty() ||
                    phone.isEmpty() || pass.isEmpty() || cpass.isEmpty()) {

                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Password match check
            if (!pass.equals(cpass)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // TODO: Add registration logic (Firebase / API)
            Toast.makeText(this, "Registered Successfully", Toast.LENGTH_SHORT).show();

            // start register process
            progressDialog = new ProgressDialog(RegisterActivity.this);
            progressDialog.setMessage("Please Wait");
            progressDialog.setCanceledOnTouchOutside(false);
            progressDialog.show();
            RegisterUser(fullName,address,phone,email,pass);
          
            finish();
        });

        // ---- ALREADY LOGIN ----
        alreadyLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginPage.class));
            finish();
        });
    

    }

    //Register method using AsyncHttp
    private void RegisterUser(String fullName, String address, String phone, String email, String pass) {



        RequestParams params = new RequestParams();
        params.put("name", fullName);
        params.put("address", address);
        params.put("mobileno", phone);
        params.put("email", email);
        params.put("password", pass);

        AsyncHttpClient client = new AsyncHttpClient();
        client.post(Urls.RegisterUser, params, new AsyncHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, cz.msebera.android.httpclient.Header[] headers, byte[] responseBody) {
                progressDialog.dismiss();

                try {
                    String res = new String(responseBody);
                    JSONObject jsonObject = new JSONObject(res);

                    int success = jsonObject.getInt("success");
                    String message = jsonObject.getString("message");

                    Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();

                    if (success == 1) {
                        // Move to login page
                        startActivity(new Intent(RegisterActivity.this, LoginPage.class));
                        finish();
                    }

                } catch (Exception e) {
                    Toast.makeText(RegisterActivity.this, "JSON Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressDialog.dismiss();

                Toast.makeText(RegisterActivity.this,
                        "Failed: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

}