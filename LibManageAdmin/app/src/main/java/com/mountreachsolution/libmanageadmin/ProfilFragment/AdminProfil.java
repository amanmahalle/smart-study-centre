package com.mountreachsolution.libmanageadmin.ProfilFragment;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mountreachsolution.libmanageadmin.R;
import com.mountreachsolution.libmanageadmin.common.Urls;
import com.mountreachsolution.libmanageadmin.common.VolleyMultipartRequest;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import cz.msebera.android.httpclient.Header;
import de.hdodenhof.circleimageview.CircleImageView;

public class AdminProfil extends AppCompatActivity {

    ImageView ivBack, getImage;
    CircleImageView profileImage;
    TextView userName, userEmail, passwordError;
    EditText email, PhoneNumber, password;
    String email1;
    ProgressDialog progressDialog;
    Bitmap bitmap;
    Uri filepath;
    private int pick_image_request = 789;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profil);

        ivBack = findViewById(R.id.ivBack);
        profileImage = findViewById(R.id.profileImage);
        getImage = findViewById(R.id.getImage);

        userName = findViewById(R.id.userName);
        userEmail = findViewById(R.id.userEmail);

        email = findViewById(R.id.email);
        PhoneNumber = findViewById(R.id.PhoneNumber);
        password = findViewById(R.id.password);

        passwordError = findViewById(R.id.passwordError);

        ivBack.setOnClickListener(v -> onBackPressed());

        // Get stored email
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        email1 = prefs.getString("email", "");

        // Loading Dialog
        progressDialog = new ProgressDialog(AdminProfil.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.show();

        fetchUserData(email1);

        getImage.setOnClickListener(v -> SelectUserProfileImage());
    }
//selecting image  from gallery and setting it on profile image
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
                profileImage.setImageBitmap(bitmap);
                UserImageSaveToDatabase(bitmap, email1);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void UserImageSaveToDatabase(Bitmap bitmap, String strTitle) {
        VolleyMultipartRequest volleyMultipartRequest = new VolleyMultipartRequest(Request.Method.POST, Urls.ulodeImage,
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

    private void fetchUserData(String emailValue) {

        AsyncHttpClient client = new AsyncHttpClient();
        RequestParams params = new RequestParams();
        params.put("email", emailValue);

        client.post(Urls.getAdminData, params, new JsonHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {

                    if (response.getInt("success") == 1) {

                        JSONObject data = response.getJSONObject("data");

                        String nameText = data.getString("fullname");
                        String addressText = data.getString("address");
                        String emailText = data.getString("email");
                        String mobileText = data.getString("mobileno");
                        String imageUrl = data.getString("image");

                        // Set Data Correctly
                        userName.setText(nameText);
                        userEmail.setText(addressText);   // Correct
                        email.setText(emailText);
                        PhoneNumber.setText(mobileText);
                        password.setText("********"); // optional

                        progressDialog.dismiss();

                        // Load Image
                        Glide.with(AdminProfil.this)
                                .load(Urls.imageAddress + imageUrl)
                                .placeholder(R.drawable.baseline_person_24)
                                .error(R.drawable.baseline_person_24)
                                .into(profileImage);

                    } else {
                        Toast.makeText(AdminProfil.this,
                                response.getString("message"), Toast.LENGTH_SHORT).show();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(AdminProfil.this,
                            "Something went wrong", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers,
                                  Throwable throwable, JSONObject errorResponse) {
                Toast.makeText(AdminProfil.this,
                        "Failed to connect to server", Toast.LENGTH_SHORT).show();
                progressDialog.dismiss();
            }
        });
    }
}
