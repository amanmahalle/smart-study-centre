package com.mountreachsolution.libmanageadmin.Fragment;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mountreachsolution.libmanageadmin.LoginPage;
import com.mountreachsolution.libmanageadmin.ProfilFragment.AddLibDetails;
import com.mountreachsolution.libmanageadmin.ProfilFragment.AddNotice;
import com.mountreachsolution.libmanageadmin.ProfilFragment.AdminProfil;
import com.mountreachsolution.libmanageadmin.ProfilFragment.Privacy;
import com.mountreachsolution.libmanageadmin.R;
import com.mountreachsolution.libmanageadmin.common.Urls;

import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;
import de.hdodenhof.circleimageview.CircleImageView;


public class Profil extends Fragment {

    LinearLayout topBar, profileHeader, addLibDetails, addNotice, privacyRow;
    CircleImageView profileImage;
    TextView profileName, profileJob, logoutText;
    ImageView editIcon;
    ProgressDialog progressDialog;

    String email;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view= inflater.inflate(R.layout.fragment_profil, container, false);

        progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Log out");
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.show();

        topBar = view.findViewById(R.id.topBar);
        profileHeader = view.findViewById(R.id.profileHeader);
        addLibDetails = view.findViewById(R.id.addLibDetails);
        addNotice = view.findViewById(R.id.AddNotice);
        privacyRow = view.findViewById(R.id.privacyRow);

        profileImage = view.findViewById(R.id.profileImage);
        editIcon = view.findViewById(R.id.editIcon);

        profileName = view.findViewById(R.id.profileName);
        profileJob = view.findViewById(R.id.profileJob);
        logoutText = view.findViewById(R.id.logoutText);

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
         email = prefs.getString("email", "");  // "" → default value if email not found


        logoutText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                progressDialog = new ProgressDialog(getContext());
                progressDialog.setMessage("Log out");
                progressDialog.setCanceledOnTouchOutside(false);
                progressDialog.show();

                logoutUser();
            }
        });
        editIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getContext(), AdminProfil.class);
                startActivity(i);
            }
        });
        addLibDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getContext(), AddLibDetails.class);
                startActivity(i);
            }
        });
        addNotice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getContext(), AddNotice.class);
                startActivity(i);
            }
        });
        privacyRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getContext(), Privacy.class);
                startActivity(i);
            }
        });
        fetchUserData(email);




        return view;
    }

    private void logoutUser() {
        SharedPreferences prefs = requireActivity()
                .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();           // Clears all saved user data
        editor.apply();

        Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();

        // Redirect to Login Activity
        progressDialog.dismiss();
        Intent intent = new Intent(requireActivity(), LoginPage.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                Intent.FLAG_ACTIVITY_CLEAR_TASK |
                Intent.FLAG_ACTIVITY_NEW_TASK);

        startActivity(intent);

    }

    private void fetchUserData(String email) {

        AsyncHttpClient client = new AsyncHttpClient();
        RequestParams params = new RequestParams();
        params.put("email", email);

        client.post(Urls.getAdminData, params, new JsonHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, cz.msebera.android.httpclient.Header[] headers, JSONObject response) {
                super.onSuccess(statusCode, headers, response);
                try {
                    if (response.getInt("success") == 1) {

                        JSONObject data = response.getJSONObject("data");

                        String nameText = data.getString("fullname");
                        String addressText = data.getString("address");
                        String emailText = data.getString("email");
                        String mobileText = data.getString("mobileno");
                        String imageUrl = data.getString("image");  // file name from database

                        // ==== Show Data on TextViews ====
                        profileName.setText(nameText);
                        profileJob.setText(addressText); // Or any other field you want

                        progressDialog.dismiss();

                        // ==== Load Image using Glide ====
                        // image folder: https://yourdomain.com/uploads/<filename>
                        Glide.with(requireContext())
                                .load(Urls.imageAddress+ imageUrl)
                                .placeholder(R.drawable.baseline_person_24)
                                .error(R.drawable.baseline_person_24)
                                .into(profileImage);

                    } else {
                        Toast.makeText(requireContext(),
                                response.getString("message"), Toast.LENGTH_SHORT).show();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                Toast.makeText(requireContext(), "Failed to connect to server", Toast.LENGTH_SHORT).show();
            }
        });
    }


}