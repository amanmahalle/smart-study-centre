package com.mountreachsolution.libmanageadmin.Fragment;

import static android.content.Context.MODE_PRIVATE;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;


import android.widget.SearchView;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.appbar.MaterialToolbar;
import com.mountreachsolution.libmanageadmin.Adapter.StudentAdapter;
import com.mountreachsolution.libmanageadmin.POJO.PojoStudentDataAll;
import com.mountreachsolution.libmanageadmin.R;
import com.mountreachsolution.libmanageadmin.Top_menu.AboutUsActivity;
import com.mountreachsolution.libmanageadmin.Top_menu.Bill;
import com.mountreachsolution.libmanageadmin.Top_menu.EmergencyCallActivity;
import com.mountreachsolution.libmanageadmin.Top_menu.LockActiity;
import com.mountreachsolution.libmanageadmin.Top_menu.ReportIssueActivity;
import com.mountreachsolution.libmanageadmin.Top_menu.ReportedIsssude;
import com.mountreachsolution.libmanageadmin.Top_menu.UpdateDataActivity;
import com.mountreachsolution.libmanageadmin.Top_menu.addMemberhip;
import com.mountreachsolution.libmanageadmin.common.Urls;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class HomeFragment extends Fragment {

    ProgressDialog progressDialog;
    RecyclerView recyclerView;
    TextView noData;
    StudentAdapter adapter;
    ArrayList<PojoStudentDataAll> list;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);




        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        ((AppCompatActivity) requireActivity()).setSupportActionBar(toolbar);

        setHasOptionsMenu(true);

        recyclerView = view.findViewById(R.id.rvHomeFrgmentCategory);
        noData = view.findViewById(R.id.NoData);
        SearchView searchView = view.findViewById(R.id.serachview);

        list = new ArrayList<>();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        progressDialog = new ProgressDialog(getActivity());
        progressDialog.setMessage("Loading Data...");
        progressDialog.setCancelable(false);

        adapter = new StudentAdapter(getContext(), list, () -> {
            list.clear();
            adapter.notifyDataSetChanged();
            loadData();
        });

        recyclerView.setAdapter(adapter);

        loadData();

        // SEARCH HANDLER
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

        return view;
    }






    private void loadData() {

        progressDialog.show();

        StringRequest request = new StringRequest(Request.Method.GET, Urls.getAllStudent,
                response -> {
                    try {
                        list.clear();

                        JSONObject obj = new JSONObject(response);

                        if (obj.getInt("success") == 1) {

                            JSONArray arr = obj.getJSONArray("data");

                            for (int i = 0; i < arr.length(); i++) {

                                JSONObject s = arr.getJSONObject(i);

                                PojoStudentDataAll st = new PojoStudentDataAll(
                                        s.getString("id"),
                                        s.getString("name"),
                                        s.getString("number"),
                                        s.getString("email"),
                                        s.getString("address"),
                                        s.getString("adharno"),
                                        s.getString("domain"),
                                        s.getString("roomtype"),
                                        s.getString("paymentmode"),
                                        s.getString("username"),
                                        s.getString("password"),
                                        s.getString("setNo"),
                                        s.getString("image"),
                                        s.getString("status")
                                );

                                list.add(st);
                            }
                        }

                        checkListAndUpdateUI();
                        progressDialog.dismiss();

                    } catch (Exception e) {
                        e.printStackTrace();
                        progressDialog.dismiss();
                    }
                },
                error -> progressDialog.dismiss());

        RequestQueue queue = Volley.newRequestQueue(getContext());
        queue.add(request);
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.top_menu, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.TUpdate) startActivity(new Intent(getActivity(), UpdateDataActivity.class));
        else if (id == R.id.TCall) startActivity(new Intent(getActivity(), EmergencyCallActivity.class));
        else if (id == R.id.TAboutUs) startActivity(new Intent(getActivity(), AboutUsActivity.class));
        else if (id == R.id.TReport) startActivity(new Intent(getActivity(), ReportIssueActivity.class));
        else if (id == R.id.TLock) startActivity(new Intent(getActivity(), LockActiity.class));
        else if (id == R.id.TReported) startActivity(new Intent(getActivity(), ReportedIsssude.class));
        else if (id == R.id.TMem) startActivity(new Intent(getActivity(), addMemberhip.class));
        else if (id == R.id.Tbill) startActivity(new Intent(getActivity(), Bill.class));

        return super.onOptionsItemSelected(item);
    }

    private void checkListAndUpdateUI() {

        if (list.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            noData.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            noData.setVisibility(View.GONE);


            adapter.fullList = new ArrayList<>(list);

            adapter.notifyDataSetChanged();
        }
    }
}
