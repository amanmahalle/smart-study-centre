package com.mountreachsolution.libmanageadmin.ProfilFragment;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.*;
import com.mountreachsolution.libmanageadmin.R;
import com.mountreachsolution.libmanageadmin.common.Urls;
import com.mountreachsolution.libmanageadmin.common.VolleyMultipartRequest;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class AddLibDetails extends AppCompatActivity {

    // PUBLIC STRINGS
    public String libName = "";
    public String libAddress = "";
    public String startTime = "";
    public String endTime = "";
    public String latitude = "";
    public String longitude = "";
    public String libraryImagePath = "";
    public String Ac = "";
    public String Normal = "";
    String userEmail ,userNumber;

    // VIEWS
    EditText etLibName, etLibAddress, etStartTime, etEndTime, etLatitude, etLongitude,etAc,etNormal;
    ImageView ivLibraryImage;
    Button btnAddImage, btnRegisterLib;

    // LOCATION
    FusedLocationProviderClient fusedLocationProviderClient;
    LocationRequest locationRequest;
    private static final int LOCATION_REQUEST_CODE = 101;

    Bitmap bitmap;
    Uri filepath;
    private int pick_image_request = 789;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_lib_details);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        userEmail = prefs.getString("email", "");  // "" → default value if email not found
        userNumber = prefs.getString("mobileNo", "");  // "" → default value if number not found

        // FIND VIEWS
        etLibName = findViewById(R.id.etLibName);
        etLibAddress = findViewById(R.id.etLibAddress);
        etStartTime = findViewById(R.id.etStartTime);
        etEndTime = findViewById(R.id.etEndTime);
        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);
        etAc = findViewById(R.id.etAcSets);
        etNormal = findViewById(R.id.etNormalSets);
        ivLibraryImage = findViewById(R.id.ivLibraryImage);
        btnAddImage = findViewById(R.id.btnAddImage);
        btnRegisterLib = findViewById(R.id.btnRegisterLib);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        // AUTO FETCH LOCATION
        createLocationRequest();
        fetchLocation();

        // TIME PICKERS
        etStartTime.setOnClickListener(v -> openTimePicker(etStartTime, true));
        etEndTime.setOnClickListener(v -> openTimePicker(etEndTime, false));

        // IMAGE PICKER
        btnAddImage.setOnClickListener(v -> SelectUserProfileImage());

        // REGISTER BUTTON
        btnRegisterLib.setOnClickListener(v -> registerLibrary());
    }

    // LOCATION REQUEST CONFIG
    private void createLocationRequest() {
        locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(2000);
        locationRequest.setFastestInterval(1000);
        locationRequest.setNumUpdates(1);
    }

    private void fetchLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_REQUEST_CODE);
            return;
        }

        fusedLocationProviderClient.requestLocationUpdates(locationRequest, new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    latitude = String.valueOf(location.getLatitude());
                    longitude = String.valueOf(location.getLongitude());
                    etLatitude.setText(latitude);
                    etLongitude.setText(longitude);
                } else {
                    Toast.makeText(AddLibDetails.this, "Unable to fetch location. Ensure GPS is ON.", Toast.LENGTH_SHORT).show();
                }
            }
        }, Looper.getMainLooper());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchLocation();
            } else {
                Toast.makeText(this, "Location permission required!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // TIME PICKER
    private void openTimePicker(EditText targetEditText, boolean isStart) {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(this, (view, selectedHour, selectedMinute) -> {
            String time = selectedHour + ":" + (selectedMinute < 10 ? "0" + selectedMinute : selectedMinute);
            targetEditText.setText(time);
            if (isStart) startTime = time; else endTime = time;
        }, hour, minute, false);
        dialog.show();
    }

    // IMAGE PICKER
    private void SelectUserProfileImage() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Image For Profile"), pick_image_request);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == pick_image_request && resultCode == RESULT_OK && data != null) {
            filepath = data.getData();
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), filepath);
                ivLibraryImage.setImageBitmap(bitmap);
               
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // REGISTER LIBRARY
    private void registerLibrary() {
        libName = etLibName.getText().toString();
        libAddress = etLibAddress.getText().toString();
        latitude = etLatitude.getText().toString();
        longitude = etLongitude.getText().toString();
        Ac = etAc.getText().toString();
        Normal = etNormal.getText().toString();

        if (libName.isEmpty() || libAddress.isEmpty() || startTime.isEmpty() || endTime.isEmpty()
                || latitude.isEmpty() || longitude.isEmpty()) {
            Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        // NOW ALL DATA IS SAVED IN PUBLIC STRINGS
        // You can now send it to your server, or database
       RegsiterShop(libName,libAddress,userNumber,userEmail,latitude,longitude,startTime,endTime,Ac,Normal);
    }

    private void RegsiterShop(String libName, String libAddress, String userNumber, String userEmail,
                              String latitude, String longitude, String startTime, String endTime,String ac,String normal) {




        StringRequest stringRequest = new StringRequest(Request.Method.POST, Urls.addLibinfo,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        int success = jsonObject.getInt("success");
                        String message = jsonObject.getString("message");

                        if (success == 1) {
                            saveAcAndNormal(ac, normal);
                            Toast.makeText(getApplicationContext(), "Registration Successful", Toast.LENGTH_SHORT).show();
                            UserImageSaveToDatabase(bitmap, userEmail);
                            clearAllFields();
                            
                        } else {
                            Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(getApplicationContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(getApplicationContext(),
                            "Volley Error: " + error.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();

                params.put("name", libName);
                params.put("address", libAddress);
                params.put("mobileno", userNumber);
                params.put("email", userEmail);
                params.put("lattitude", latitude);
                params.put("logitude", longitude);
                params.put("starttime", startTime);
                params.put("endtime", endTime);
                params.put("ac", ac);
                params.put("normal", normal);

                return params;
            }
        };

        // Timeout fix
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                15000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }

    private void saveAcAndNormal(String ac, String normal) {
        SharedPreferences prefs = getSharedPreferences("LibraryPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("setAcAvailable", ac);
        editor.putString("setNormalAvailable", normal);

        editor.apply();  // save data
    }


    private void clearAllFields() {
        etLibName.setText("");
        etLibAddress.setText("");
        etStartTime.setText("");
        etEndTime.setText("");
        etLatitude.setText("");
        etLongitude.setText("");
        etAc.setText("");
        etNormal.setText("");

        // Reset bitmap & image
        bitmap = null;
        ivLibraryImage.setImageResource(0);  // Remove image preview
        ivLibraryImage.setImageDrawable(null); // Extra safety

        // Clear stored public variables
        libName = "";
        libAddress = "";
        startTime = "";
        endTime = "";
        latitude = "";
        longitude = "";
        Ac = "";
        Normal = "";

        Toast.makeText(this, "All fields cleared", Toast.LENGTH_SHORT).show();
    }

    private void UserImageSaveToDatabase(Bitmap bitmap, String strTitle) {
        VolleyMultipartRequest volleyMultipartRequest = new VolleyMultipartRequest(Request.Method.POST, Urls.libimage,
                response -> Toast.makeText(this, "Image saved as profile for " + strTitle, Toast.LENGTH_SHORT).show(),
                error -> {
                    String errorMsg = error.getMessage();
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        errorMsg = new String(error.networkResponse.data);
                    }
                    Log.e("UploadError", errorMsg);
                    Toast.makeText(this, "Upload Error: " + errorMsg, Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> parms = new HashMap<>();
                parms.put("tags", strTitle);
                return parms;
            }

            @Override
            protected Map<String, DataPart> getByteData() throws AuthFailureError {
                Map<String, DataPart> parms = new HashMap<>();
                long imagename = System.currentTimeMillis();
                parms.put("pic", new DataPart(imagename + ".jpeg", getFileDataFromBitmap(bitmap)));
                return parms;
            }
        };

        Volley.newRequestQueue(this).add(volleyMultipartRequest);
    }
    private byte[] getFileDataFromBitmap(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
    }




}
