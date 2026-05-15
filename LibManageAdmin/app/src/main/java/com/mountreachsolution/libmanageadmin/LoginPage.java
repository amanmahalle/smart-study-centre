package com.mountreachsolution.libmanageadmin;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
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
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mountreachsolution.libmanageadmin.common.Urls;

import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;

public class LoginPage extends AppCompatActivity {


    EditText emailInput, passwordInput;
    AppCompatButton loginButton;
    TextView createAccount, forgetPassword;
    CheckBox rememberMe;
    ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login_page);
        // ------ FIND VIEWS ------
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        createAccount = findViewById(R.id.createAccount);
        forgetPassword = findViewById(R.id.ForgetPassword);
        rememberMe = findViewById(R.id.rememberMe);


        // ------ LOGIN BUTTON CLICK ------
        loginButton.setOnClickListener(v -> {

            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            //---------- EMPTY CHECK ----------
            if (email.isEmpty()) {
                Toast.makeText(LoginPage.this, "Please enter email or mobile no", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.isEmpty()) {
                Toast.makeText(LoginPage.this, "Please enter password", Toast.LENGTH_SHORT).show();
                return;
            }

            // If not empty → Call Login Method
            loginUser(email, password);
        });


        // ------ CREATE ACCOUNT CLICK ------
        createAccount.setOnClickListener(v -> {
            Intent intent = new Intent(LoginPage.this, RegisterActivity.class);
            startActivity(intent);
        });

        // ------ FORGET PASSWORD CLICK ------
        forgetPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginPage.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }

    private void loginUser(String login, String password) {
        progressDialog = new ProgressDialog(LoginPage.this);
        progressDialog.setMessage("Logging in...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        RequestParams params = new RequestParams();
        params.put("login", login);
        params.put("password", password);

        AsyncHttpClient client = new AsyncHttpClient();

        // Use the correct login URL, not RegisterUser
        client.post(Urls.AdminLogin, params, new JsonHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                progressDialog.dismiss();

                try {
                    // No need to convert to string and back to JSONObject
                    // response is already a JSONObject
                    int success = response.getInt("success");
                    String message = response.getString("message");

                    Toast.makeText(LoginPage.this, message, Toast.LENGTH_SHORT).show();

                    if (success == 1) {
                        // Login successful - get user data
                        JSONObject userObject = response.getJSONObject("user");

                        String userId = userObject.getString("id");
                        String fullName = userObject.getString("fullname");
                        String email = userObject.getString("email");
                        String mobileNo = userObject.getString("mobileno");
                        String address = userObject.getString("address");

                        // Save user data to SharedPreferences
                        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putString("userId", userId);
                        editor.putString("fullName", fullName);
                        editor.putString("email", email);
                        editor.putString("mobileNo", mobileNo );
                        editor.putString("address", address);
                        editor.putBoolean("isLoggedIn", true);
                        editor.apply();

                        // Move to main activity
                        startActivity(new Intent(LoginPage.this, HomePage.class));
                        finish();
                    }

                } catch (Exception e) {
                    Toast.makeText(LoginPage.this, "JSON Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                progressDialog.dismiss();

                String errorMessage = "Login Failed: ";
                if (throwable != null) {
                    errorMessage += throwable.getMessage();
                } else if (errorResponse != null) {
                    errorMessage += "Status Code: " + statusCode;
                } else {
                    errorMessage += "Unknown error";
                }

                Toast.makeText(LoginPage.this, errorMessage, Toast.LENGTH_LONG).show();
            }

            // Add this method to handle other failure cases
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                progressDialog.dismiss();
                Toast.makeText(LoginPage.this, "Network Error: " + throwable.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

}
