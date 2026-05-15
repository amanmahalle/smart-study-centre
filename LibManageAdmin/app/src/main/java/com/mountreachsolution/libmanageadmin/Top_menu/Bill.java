package com.mountreachsolution.libmanageadmin.Top_menu;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.mountreachsolution.libmanageadmin.Adapter.PaymentAdapter;
import com.mountreachsolution.libmanageadmin.POJO.PaymentModel;
import com.mountreachsolution.libmanageadmin.R;
import com.mountreachsolution.libmanageadmin.common.Urls;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class Bill extends AppCompatActivity {

    RecyclerView rvMemberships;
    ProgressDialog progressDialog;
    ArrayList<PaymentModel> paymentList = new ArrayList<>();
    SearchView searchView;
    PaymentAdapter adapter;
    TextView tvMonthName, tvMonthAmount;
    ProgressBar monthProgressBar;
    LinearLayout layoutMonths;
    TextView tvTotalCollection;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill);

        rvMemberships = findViewById(R.id.rvMemberships);
        searchView = findViewById(R.id.serachview);
        layoutMonths = findViewById(R.id.layoutMonths);
        tvTotalCollection = findViewById(R.id.tvTotalCollection);


        rvMemberships.setLayoutManager(new LinearLayoutManager(this));

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading Bills...");
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.show();

        loadPayments();

        // search
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {

                if (adapter != null) {
                    adapter.getFilter().filter(newText);
                }
                return true;
            }
        });
    }

    private void loadPayments() {

        StringRequest request = new StringRequest(Request.Method.POST, Urls.getBill,
                response -> {

                    try {

                        JSONObject obj = new JSONObject(response);

                        if (obj.getInt("success") == 1) {

                            JSONArray arr = obj.getJSONArray("data");

                            for (int i = 0; i < arr.length(); i++) {

                                JSONObject o = arr.getJSONObject(i);

                                PaymentModel m = new PaymentModel(
                                        o.getString("id"),
                                        o.getString("name"),
                                        o.getString("email"),
                                        o.getString("contact"),
                                        o.getString("memberhip"),
                                        o.getString("deudate"),
                                        o.getString("paymentmode"),
                                        o.getString("paymentstatus"),
                                        o.getString("amount")
                                );

                                paymentList.add(m);
                            }

                            adapter = new PaymentAdapter(Bill.this, paymentList);
                            rvMemberships.setAdapter(adapter);
                            showMonthlyProgress();
                        }

                    } catch (Exception ignored) {
                    }

                    progressDialog.dismiss();

                }, error -> progressDialog.dismiss());

        Volley.newRequestQueue(this).add(request);
    }

    private void showMonthlyProgress() {
        layoutMonths.removeAllViews();

        int[] totalPerMonth = new int[12];
        int[] paidPerMonth = new int[12];
        int grandTotal = 0;
        int grandPaid = 0;

        // 1️⃣ Calculate totals per month
        for (PaymentModel m : paymentList) {
            try {
                java.time.LocalDate dueDate = java.time.LocalDate.parse(m.getDeudate().trim());
                int monthIndex = dueDate.getMonthValue() - 1; // Jan = 0

                int amount = (int) Double.parseDouble(m.getAmount().replace(",", "").trim());
                totalPerMonth[monthIndex] += amount;

                if (m.getPaymentstatus().equalsIgnoreCase("paid")) {
                    paidPerMonth[monthIndex] += amount;
                }

                grandTotal += amount;
                if (m.getPaymentstatus().equalsIgnoreCase("paid")) {
                    grandPaid += amount;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 2️⃣ Show grand total at top
        tvTotalCollection.setText("Total Collected: ₹" + grandPaid + " / ₹" + grandTotal);

        // 3️⃣ Create month-wise progress bars
        String[] months = new java.text.DateFormatSymbols().getMonths();

        for (int i = 0; i < 12; i++) {

            // Month Container
            LinearLayout monthLayout = new LinearLayout(this);
            monthLayout.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(200, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(8,8,8,8);
            monthLayout.setLayoutParams(params);

            // Month Name
            TextView tvMonth = new TextView(this);
            tvMonth.setText(months[i].substring(0,3));
            tvMonth.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            tvMonth.setTextColor(getResources().getColor(R.color.black));
            tvMonth.setTextSize(14);
            monthLayout.addView(tvMonth);

            // ProgressBar
            ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            LinearLayout.LayoutParams pbParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 20);
            pbParams.topMargin = 8;
            pb.setLayoutParams(pbParams);
            pb.setMax(totalPerMonth[i]==0?1:totalPerMonth[i]);
            pb.setProgress(paidPerMonth[i]);

            // 4️⃣ Color code based on % collected
            int percent = totalPerMonth[i]==0?0:(paidPerMonth[i]*100/totalPerMonth[i]);
            if (percent >= 80) {
                pb.getProgressDrawable().setColorFilter(
                        getResources().getColor(R.color.green), android.graphics.PorterDuff.Mode.SRC_IN);
            } else if (percent >= 50) {
                pb.getProgressDrawable().setColorFilter(
                        getResources().getColor(R.color.orange), android.graphics.PorterDuff.Mode.SRC_IN);
            } else {
                pb.getProgressDrawable().setColorFilter(
                        getResources().getColor(R.color.red), android.graphics.PorterDuff.Mode.SRC_IN);
            }

            // Animate progress
            android.animation.ObjectAnimator.ofInt(pb, "progress", 0, paidPerMonth[i])
                    .setDuration(800)
                    .start();

            monthLayout.addView(pb);

            // Amount Text
            TextView tvAmount = new TextView(this);
            tvAmount.setText("₹" + paidPerMonth[i] + " / ₹" + totalPerMonth[i]);
            tvAmount.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            tvAmount.setTextSize(12);
            monthLayout.addView(tvAmount);

            layoutMonths.addView(monthLayout);
        }
    }


}
