package com.mountreachsolution.libmanageadmin.Fragment;

import static android.content.Context.MODE_PRIVATE;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.mountreachsolution.libmanageadmin.Adapter.SeatAdapter;
import com.mountreachsolution.libmanageadmin.R;
import com.mountreachsolution.libmanageadmin.common.Urls;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cz.msebera.android.httpclient.Header;

public class NewAdmission extends Fragment {

    EditText etFullName, etMobile, etEmail, etAddress, etAadhar;
    Spinner spinnerDomain;
    RadioGroup rgRoomType, rgPaymentMode;
    RadioButton rbAcRoom, rbNonAcRoom, rbOnline, rbCash;
    AppCompatButton btnRegisterStudent;

    String sName, sMobile, sEmail, sAddress, sAadhar, sDomain, sRoomType, sPaymentMode;
    String SeatNo = "";
    String ac;
    String normal;
    ArrayList<Integer> bookedAcSeats = new ArrayList<>();
    ArrayList<Integer> bookedNormalSeats = new ArrayList<>();



    public NewAdmission() { }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_new_admission, container, false);
        getAcAndNormal();
        getBookedSeats();

        // Initialize all views
        etFullName = view.findViewById(R.id.etFullName);
        etMobile = view.findViewById(R.id.etMobile);
        etEmail = view.findViewById(R.id.etEmail);
        etAddress = view.findViewById(R.id.etAddress);
        etAadhar = view.findViewById(R.id.etAadhar);

        spinnerDomain = view.findViewById(R.id.spinnerDomain);

        rgRoomType = view.findViewById(R.id.rgRoomType);
        rbAcRoom = view.findViewById(R.id.rbAcRoom);
        rbNonAcRoom = view.findViewById(R.id.rbNonAcRoom);

        rgPaymentMode = view.findViewById(R.id.rgPaymentMode);
        rbOnline = view.findViewById(R.id.rbOnline);
        rbCash = view.findViewById(R.id.rbCash);

        btnRegisterStudent = view.findViewById(R.id.btnRegisterStudent);

        setupDomainSpinner();

        btnRegisterStudent.setOnClickListener(v -> validateFields());

        rbAcRoom.setOnClickListener(v -> {
            showSeatSelectionDialog(Integer.parseInt(ac), bookedAcSeats);
        });
        rbNonAcRoom.setOnClickListener(v -> {
            showSeatSelectionDialog(Integer.parseInt(normal), bookedNormalSeats);
        });



        return view;
    }

    private void setupDomainSpinner() {
        String[] domainList = {"10th", "11th-12th", "Engineering", "Medical", "Commerce", "Arts", "Other"};

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, domainList);

        spinnerDomain.setAdapter(adapter);
    }

    private void validateFields() {

        sName = etFullName.getText().toString().trim();
        sMobile = etMobile.getText().toString().trim();
        sEmail = etEmail.getText().toString().trim();
        sAddress = etAddress.getText().toString().trim();
        sAadhar = etAadhar.getText().toString().trim();
        sDomain = spinnerDomain.getSelectedItem().toString();




        // ROOM TYPE
        int roomId = rgRoomType.getCheckedRadioButtonId();
        if (roomId == -1) {
            Toast.makeText(requireContext(), "Select Room Type", Toast.LENGTH_SHORT).show();
            return;
        }
        sRoomType = ((RadioButton) requireView().findViewById(roomId)).getText().toString();

        // PAYMENT MODE
        int paymentId = rgPaymentMode.getCheckedRadioButtonId();
        if (paymentId == -1) {
            Toast.makeText(requireContext(), "Select Payment Mode", Toast.LENGTH_SHORT).show();
            return;
        }
        sPaymentMode = ((RadioButton) requireView().findViewById(paymentId)).getText().toString();

        // VALIDATIONS
        if (sName.isEmpty()) {
            etFullName.setError("Enter name");
            return;
        }
        if (sMobile.length() != 10) {
            etMobile.setError("Enter 10-digit number");
            return;
        }
        if (!sEmail.contains("@")) {
            etEmail.setError("Invalid email");
            return;
        }
        if (sAddress.isEmpty()) {
            etAddress.setError("Enter address");
            return;
        }
        if (sAadhar.length() != 12) {
            etAadhar.setError("Aadhar must be 12 digits");
            return;
        }

        if (sPaymentMode.equals("Online")) {
            showQRDialog();
        } else {
            addMember(sName, sMobile, sEmail, sAddress, sAadhar, sDomain, sRoomType, sPaymentMode);
        }
    }


    private void showQRDialog() {

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View dialogView = inflater.inflate(R.layout.dialog_qr, null);

        ImageView qrImage = dialogView.findViewById(R.id.qrImage);
        qrImage.setImageResource(R.drawable.qr);

        AlertDialog.Builder dialog = new AlertDialog.Builder(requireContext());
        dialog.setTitle("Scan & Pay ₹1000");
        dialog.setView(dialogView);

        // USER HAS PAID → Register
        dialog.setPositiveButton("I Have Paid", (d, which) -> {
            d.dismiss();
            addMember(sName, sMobile, sEmail, sAddress, sAadhar, sDomain, sRoomType, sPaymentMode);
        });

        // USER PRESSED CANCEL → Still register
        dialog.setNegativeButton("Cancel", (d, which) -> {
            d.dismiss();
            addMember(sName, sMobile, sEmail, sAddress, sAadhar, sDomain, sRoomType, sPaymentMode);
        });

        dialog.show();
    }



    // VOLLEY WEB SERVICE
    private SharedPreferences getSeatPrefs() {
        return requireContext().getSharedPreferences("SeatPrefs", requireContext().MODE_PRIVATE);
    }

    private void addMember(String name, String number, String email, String address,
                           String adharno, String domain, String roomtype, String paymentmode) {

        StringRequest request = new StringRequest(Request.Method.POST, Urls.addNewstudnet,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);

                        if (obj.getInt("success") == 1) {

                            Toast.makeText(requireContext(), "Student Registered Successfully", Toast.LENGTH_SHORT).show();

                            // -------------------------------
                            // Generate Username & Password
                            // -------------------------------

                            String username = name.replaceAll("\\s+", "").substring(0, 3).toLowerCase()
                                    + number.substring(number.length() - 4);

                            String password = "P" + (int) (Math.random() * 900000 + 100000); // random 6-digit
                            // Get current date
                            // Get current date
                            LocalDate today = LocalDate.now();

// Format date as string
                            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                            String dateString = today.format(formatter);



                            // -------------------------------
                            // Open Gmail Compose Screen
                            // -------------------------------
                            updateUserCredentials(email,username,password,SeatNo,dateString);
                            sendEmailToUser(email, username, password,SeatNo);

                        } else {
                            Toast.makeText(requireContext(), obj.getString("message"), Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }

                },
                error -> Toast.makeText(requireContext(), "Volley Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("name", name);
                params.put("number", number);
                params.put("email", email);
                params.put("address", address);
                params.put("adharno", adharno);
                params.put("domain", domain);
                params.put("roomtype", roomtype);
                params.put("paymentmode", paymentmode);

                return params;
            }
        };

        Volley.newRequestQueue(requireContext()).add(request);
    }


    private void sendEmailToUser(String toEmail, String username, String password,String set) {

        String subject = "Student Registration Successful ✔";

        String body = "Dear Student,\n\n" +
                "Your Lib registration is completed successfully.\n\n" +
                "Your Login Credentials:\n" +
                "-----------------------------\n" +
                "Username : " + username + "\n" +
                "Password : " + password + "\n" +
                "Seat No : " + set + "\n" +
                "-----------------------------\n\n" +
                "Please keep these details safe and do not share them with anyone.\n\n" +
                "Thank you,\n" +
                "Lib Management Team";

        Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.setType("message/rfc822"); // forces only email apps
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{toEmail});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, body);

        try {
            startActivity(Intent.createChooser(emailIntent, "Send Email"));
        } catch (Exception e) {
            Toast.makeText(requireContext(), "No Email app found!", Toast.LENGTH_SHORT).show();
        }
    }
    private void updateUserCredentials(String email, String username, String password,String setno,String date) {

        StringRequest request = new StringRequest(Request.Method.POST,
                Urls.addUserpassStud,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);

                        if (obj.getInt("success") == 1) {
                            Toast.makeText(requireContext(), "Credentials saved on server", Toast.LENGTH_SHORT).show();
                            clearAllFields();
                        } else {
                            Toast.makeText(requireContext(), obj.getString("message"), Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(requireContext(), "Volley Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("email", email);
                p.put("username", username);
                p.put("password", password);
                p.put("setno", setno);
                p.put("date", date);
                return p;
            }
        };

        Volley.newRequestQueue(requireContext()).add(request);
    }
//clear all the data
private void clearAllFields() {

    // Clear EditTexts
    etFullName.setText("");
    etMobile.setText("");
    etEmail.setText("");
    etAddress.setText("");
    etAadhar.setText("");

    // Clear Radio Buttons
    rgRoomType.clearCheck();
    rgPaymentMode.clearCheck();

    // Reset Spinner to first item
    spinnerDomain.setSelection(0);

    // Clear temporary strings
    sName = "";
    sMobile = "";
    sEmail = "";
    sAddress = "";
    sAadhar = "";
    sRoomType = "";
    sPaymentMode = "";

    Toast.makeText(requireContext(), "Form cleared successfully", Toast.LENGTH_SHORT).show();
}

    private void getAcAndNormal() {


        AsyncHttpClient client = new AsyncHttpClient();
        client.get(Urls.getLibData, new JsonHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                super.onSuccess(statusCode, headers, response);
                try {

                    if (response.getInt("success") == 1) {

                        JSONArray dataArray = response.getJSONArray("data");

                        // Assuming you want the first row only
                        JSONObject obj = dataArray.getJSONObject(0);

                         ac = obj.getString("ac");
                         normal = obj.getString("normal");
                        Toast.makeText(getContext(), ac, Toast.LENGTH_SHORT).show();
                        Toast.makeText(getContext(), normal, Toast.LENGTH_SHORT).show();



                    } else {
                        Toast.makeText(getContext(), "No data found", Toast.LENGTH_SHORT).show();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, cz.msebera.android.httpclient.Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                Toast.makeText(getContext(), "API Failed: " + throwable.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }








    private void showSeatSelectionDialog(int totalSeats, List<Integer> bookedSeats) {

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_seat_selection, null);

        GridView gridView = view.findViewById(R.id.gridSeatsDialog);
        AppCompatButton btnConfirm = view.findViewById(R.id.btnConfirmSeat);

        SeatAdapter adapter = new SeatAdapter(requireContext(), totalSeats, bookedSeats);
        gridView.setAdapter(adapter);

        builder.setView(view);
        AlertDialog dialog = builder.create();

        btnConfirm.setOnClickListener(v -> {
            int seatNo = adapter.getSelectedSeat();

            if (seatNo == -1) {
                Toast.makeText(requireContext(), "Select a seat!", Toast.LENGTH_SHORT).show();
                return;
            }

            SeatNo = String.valueOf(seatNo);
            Toast.makeText(requireContext(), "Selected Seat: " + SeatNo, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }




    private void getBookedSeats() {

        String url = "https://yourdomain.com/getSeats.php";
        AsyncHttpClient client = new AsyncHttpClient();

        client.get(Urls.getSets, new JsonHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {

                    if (response.getInt("success") == 1) {

                        JSONArray arr = response.getJSONArray("data");

                        bookedAcSeats.clear();
                        bookedNormalSeats.clear();

                        for (int i = 0; i < arr.length(); i++) {

                            JSONObject obj = arr.getJSONObject(i);

                            String roomtype = obj.getString("roomtype");
                            int seatNo = Integer.parseInt(obj.getString("setNo"));

                            if (roomtype.equalsIgnoreCase("AC Room")) {
                                bookedAcSeats.add(seatNo);
                            } else {
                                bookedNormalSeats.add(seatNo);
                            }
                        }

                        Toast.makeText(getContext(), "Seats Loaded", Toast.LENGTH_SHORT).show();

                    } else {
                        Toast.makeText(getContext(), "No data found", Toast.LENGTH_SHORT).show();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                Toast.makeText(getContext(), "Error: " + throwable.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }





}
