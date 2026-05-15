package com.mountreachsolution.libmanageadmin.Top_menu;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.mountreachsolution.libmanageadmin.Adapter.IssueAdapter;
import com.mountreachsolution.libmanageadmin.POJO.PojoIssue;
import com.mountreachsolution.libmanageadmin.R;
import com.mountreachsolution.libmanageadmin.common.Urls;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class ReportedIsssude extends AppCompatActivity {

    ProgressDialog pd;
    RecyclerView recyclerView;
    TextView noData;
    ArrayList<PojoIssue> list = new ArrayList<>();
    IssueAdapter adapter;
    SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reported_isssude);

        recyclerView = findViewById(R.id.rvHomeFrgmentCategory);
        noData = findViewById(R.id.NoData);
        searchView = findViewById(R.id.serachview);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new IssueAdapter(this, list);
        recyclerView.setAdapter(adapter);

        loadIssues();

        searchView.setIconified(false);
        searchView.setIconifiedByDefault(false);
        searchView.requestFocus();

        // Force keyboard open
        searchView.setOnQueryTextFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.showSoftInput(searchView, InputMethodManager.SHOW_IMPLICIT);
            }
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.getFilter().filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return true;
            }
        });
    }

    private void loadIssues() {

        pd = new ProgressDialog(this);
        pd.setMessage("Loading Issues...");
        pd.setCancelable(false);
        pd.show();

        StringRequest request = new StringRequest(Request.Method.GET, Urls.getissue,
                response -> {
                    pd.dismiss();

                    try {
                        JSONObject obj = new JSONObject(response);

                        if (obj.getInt("success") == 1) {

                            JSONArray arr = obj.getJSONArray("data");
                            list.clear();

                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject s = arr.getJSONObject(i);

                                list.add(new PojoIssue(
                                        s.getString("id"),
                                        s.getString("name"),
                                        s.getString("email"),
                                        s.getString("dis"),
                                        s.getString("image")
                                ));
                            }

                            adapter.fullList = new ArrayList<>(list);
                            adapter.notifyDataSetChanged();
                            checkList();
                        } else {
                            checkList();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        checkList();
                    }
                },
                error -> {
                    pd.dismiss();
                    checkList();
                });

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    private void checkList() {
        if (list.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            noData.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            noData.setVisibility(View.GONE);
        }
    }
}
