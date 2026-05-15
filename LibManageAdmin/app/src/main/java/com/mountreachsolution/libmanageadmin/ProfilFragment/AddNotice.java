package com.mountreachsolution.libmanageadmin.ProfilFragment;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.mountreachsolution.libmanageadmin.R;
import com.mountreachsolution.libmanageadmin.common.Urls;
import com.mountreachsolution.libmanageadmin.common.VolleyMultipartRequest;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddNotice extends AppCompatActivity {
    public EditText etNoticeTitle, etNoticedis;
    public ImageView ivNoticeImage;
    public Button btnAddImage;
    public AppCompatButton btnaddNotice;

    public String noticeTitle = "";
    public String noticeDescription = "";
    public String noticeImage = "";
    public String currentDate = "";
    public String currentTime = "";

    ProgressDialog progressDialog;

    Bitmap bitmap;
    Uri filepath;
    private int pick_image_request = 789;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_notice);

        etNoticeTitle = findViewById(R.id.etNoticeTitle);
        etNoticedis = findViewById(R.id.etNoticedis);
        ivNoticeImage = findViewById(R.id.ivNoticeImage);
        btnAddImage = findViewById(R.id.btnAddImage);
        btnaddNotice = findViewById(R.id.btnaddNotice);

        // Get current date
        currentDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

// Get current time
        currentTime = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

        btnaddNotice.setOnClickListener(v -> {

            noticeTitle = etNoticeTitle.getText().toString().trim();
            noticeDescription = etNoticedis.getText().toString().trim();

            if (noticeTitle.isEmpty()) {
                etNoticeTitle.setError("Enter Title");
                return;
            }

            if (noticeDescription.isEmpty()) {
                etNoticedis.setError("Enter Description");
                return;
            }



            // If everything valid → call method
            progressDialog= new ProgressDialog(AddNotice.this);
            progressDialog.setMessage("Uploding Data");
            progressDialog.setCanceledOnTouchOutside(false);
            progressDialog.show();
            addNotice(noticeTitle, noticeDescription, currentDate, currentTime);
        });
        // IMAGE PICKER
        btnAddImage.setOnClickListener(v -> SelectUserProfileImage());


    }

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
                ivNoticeImage.setImageBitmap(bitmap);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    private void addNotice(String noticeTitle, String noticeDescription, String currentDate, String currentTime) {


        StringRequest stringRequest = new StringRequest(Request.Method.POST, Urls.AddNotice,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        int success = jsonObject.getInt("success");
                        String message = jsonObject.getString("message");

                        if (success == 1) {
                            Toast.makeText(getApplicationContext(), "Notice Added Successfully", Toast.LENGTH_SHORT).show();
                            UserImageSaveToDatabase(bitmap, currentDate);
                        } else {
                            Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(getApplicationContext(),
                        "Volley Error: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show()
        ) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();

                params.put("title", noticeTitle);
                params.put("dis", noticeDescription);
                params.put("date", currentDate);
                params.put("time", currentTime);

                return params;
            }
        };

        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                15000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
    private void UserImageSaveToDatabase(Bitmap bitmap, String strTitle) {
        VolleyMultipartRequest volleyMultipartRequest = new VolleyMultipartRequest(Request.Method.POST, Urls.NoticeImage,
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
        progressDialog.dismiss();

        Volley.newRequestQueue(this).add(volleyMultipartRequest);
    }
    private byte[] getFileDataFromBitmap(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
    }

}