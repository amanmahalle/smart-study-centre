package com.mountreachsolution.libmanageadmin.Top_menu;

import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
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
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mountreachsolution.libmanageadmin.R;
import com.mountreachsolution.libmanageadmin.common.Urls;

import org.json.JSONObject;

import java.util.Calendar;

import cz.msebera.android.httpclient.Header;

public class UpdateDataActivity extends AppCompatActivity {

    EditText etLibName, etLibAddress, etStartTime, etEndTime;
    EditText etLatitude, etLongitude, etAcSets, etNormalSets;
    AppCompatButton btnRegisterLib;
    String userEmail;
    ProgressDialog progressDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_data);
        SharedPreferences prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        userEmail = prefs.getString("email", "");  // "" → default value if email not found
        initViews();
        setClickListeners();
        fetchLibraryData();
        progressDialog=new ProgressDialog(UpdateDataActivity.this);
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.show();


    }
    private void initViews() {

        // Library Basic Details
        etLibName = findViewById(R.id.etLibName);
        etLibAddress = findViewById(R.id.etLibAddress);

        // Timings
        etStartTime = findViewById(R.id.etStartTime);
        etEndTime = findViewById(R.id.etEndTime);

        // Coordinates
        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);

        // Seats
        etAcSets = findViewById(R.id.etAcSets);
        etNormalSets = findViewById(R.id.etNormalSets);

        // Button
        btnRegisterLib = findViewById(R.id.btnRegisterLib);

    }

    private void setClickListeners() {

        // Time Pickers
        etStartTime.setOnClickListener(v -> showTimePicker(etStartTime));
        etEndTime.setOnClickListener(v -> showTimePicker(etEndTime));

        // Update Button
        btnRegisterLib.setOnClickListener(v -> validateAndSubmit());
    }

    private void showTimePicker(EditText targetField) {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) ->
                        targetField.setText(String.format("%02d:%02d", selectedHour, selectedMinute)),
                hour,
                minute,
                true
        );
        timePickerDialog.show();
    }

    private void validateAndSubmit() {

        String name = etLibName.getText().toString().trim();
        String address = etLibAddress.getText().toString().trim();
        String start = etStartTime.getText().toString().trim();
        String end = etEndTime.getText().toString().trim();
        String lat = etLatitude.getText().toString().trim();
        String lon = etLongitude.getText().toString().trim();
        String ac = etAcSets.getText().toString().trim();
        String normal = etNormalSets.getText().toString().trim();

        if (name.isEmpty() || address.isEmpty() || start.isEmpty() ||
                end.isEmpty() || lat.isEmpty() || lon.isEmpty() || ac.isEmpty() || normal.isEmpty()) {
            Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show();
            return;
        }


        progressDialog.show();
        updateLibraryData();



    }

    private void updateLibraryData() {



        AsyncHttpClient client = new AsyncHttpClient();
        RequestParams params = new RequestParams();

        params.put("email", userEmail);
        params.put("name", etLibName.getText().toString().trim());
        params.put("address", etLibAddress.getText().toString().trim());
        params.put("starttime", etStartTime.getText().toString().trim());
        params.put("endtime", etEndTime.getText().toString().trim());
        params.put("lattitude", etLatitude.getText().toString().trim());
        params.put("logitude", etLongitude.getText().toString().trim());
        params.put("ac", etAcSets.getText().toString().trim());
        params.put("normal", etNormalSets.getText().toString().trim());

        client.post(Urls.updatedata, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                try {
                    String response = new String(responseBody);
                    JSONObject json = new JSONObject(response);

                    Toast.makeText(UpdateDataActivity.this,
                            json.getString("message"),
                            Toast.LENGTH_LONG).show();
                    progressDialog.dismiss();

                } catch (Exception e) {
                    Toast.makeText(UpdateDataActivity.this,
                            "Parsing error: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                Toast.makeText(UpdateDataActivity.this,
                        "Update Failed: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchLibraryData() {



        AsyncHttpClient client = new AsyncHttpClient();
        RequestParams params = new RequestParams();
        params.put("email", userEmail);

        client.post(Urls.getLibDataE, params, new AsyncHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                try {
                    String response = new String(responseBody);
                    JSONObject json = new JSONObject(response);

                    if (json.getInt("success") == 1) {

                        JSONObject data = json.getJSONObject("data");

                        // Set values in EditTexts
                        etLibName.setText(data.getString("name"));
                        etLibAddress.setText(data.getString("address"));
                        etStartTime.setText(data.getString("starttime"));
                        etEndTime.setText(data.getString("endtime"));
                        etLatitude.setText(data.getString("lattitude"));
                        etLongitude.setText(data.getString("logitude"));
                        etAcSets.setText(data.getString("ac"));
                        etNormalSets.setText(data.getString("normal"));
                        progressDialog.dismiss();

                    } else {
                        Toast.makeText(UpdateDataActivity.this,
                                json.getString("message"),
                                Toast.LENGTH_SHORT).show();
                    }

                } catch (Exception e) {
                    Toast.makeText(UpdateDataActivity.this, "Parsing error: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(int statusCode, cz.msebera.android.httpclient.Header[] headers, byte[] responseBody, Throwable error) {
                Toast.makeText(UpdateDataActivity.this,
                        "Failed: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }



}