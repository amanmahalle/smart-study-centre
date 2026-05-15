package com.mountreachsolution.libmanageadmin.Adapter;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.mountreachsolution.libmanageadmin.POJO.PojoStudentDataAll;
import com.mountreachsolution.libmanageadmin.R;
import com.mountreachsolution.libmanageadmin.common.Urls;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder>
        implements Filterable {

    private final Context context;
    public ArrayList<PojoStudentDataAll> list;
    public ArrayList<PojoStudentDataAll> fullList;

    public interface OnStudentDeletedListener {
        void onStudentDeleted();
    }

    private final OnStudentDeletedListener listener;

    public StudentAdapter(Context context,
                          ArrayList<PojoStudentDataAll> list,
                          OnStudentDeletedListener listener) {

        this.context = context;
        this.list = list;
        this.fullList = new ArrayList<>(list);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_student, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        PojoStudentDataAll s = list.get(position);

        holder.txtName.setText(s.getName());
        holder.txtNumber.setText("Mobile: " + s.getNumber());
        holder.txtEmail.setText("Email: " + s.getEmail());
        holder.txtAddress.setText("Address: " + s.getAddress());
        holder.txtAadhar.setText("Aadhar: " + s.getAdharno());
        holder.txtDomain.setText("Domain: " + s.getDomain());
        holder.txtRoomType.setText("Room: " + s.getRoomtype());
        holder.txtPaymentMode.setText("Payment: " + s.getPaymentmode());
        holder.txtSeatNo.setText("Seat: " + s.getSetNo());
        holder.txtDate.setText("Username: " + s.getUsername());
        holder.tvSeatName.setText(s.getSetNo());

        // seat color
        switch (s.getStatus().trim().toLowerCase()) {
            case "available":
                holder.tvSeatName.setBackgroundColor(
                        context.getResources().getColor(R.color.green));
                break;

            case "absent":
                holder.tvSeatName.setBackgroundColor(
                        context.getResources().getColor(R.color.yellow));
                break;

            default:
                holder.tvSeatName.setBackgroundColor(
                        context.getResources().getColor(R.color.red));
        }

        // profile image
        Glide.with(context)
                .load(Urls.imageAddress + s.getImage())
                .placeholder(R.drawable.baseline_person_24)
                .error(R.drawable.baseline_person_24)
                .into(holder.imgStudent);

        // call
        holder.btnCall.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_DIAL);
            i.setData(Uri.parse("tel:" + s.getNumber()));
            context.startActivity(i);
        });

        // delete
        holder.btnRemove.setOnClickListener(v -> removeUser(s.getId(), holder.getBindingAdapterPosition()));
    }

    private void removeUser(String id, int position) {

        ProgressDialog pd = new ProgressDialog(context);
        pd.setMessage("Removing student...");
        pd.setCancelable(false);
        pd.show();

        StringRequest req = new StringRequest(Request.Method.POST, Urls.delUser,
                response -> {
                    pd.dismiss();
                    Toast.makeText(context, "Student removed", Toast.LENGTH_SHORT).show();

                    // remove locally
                    list.remove(position);
                    notifyItemRemoved(position);

                    if (listener != null) listener.onStudentDeleted();
                },
                error -> {
                    pd.dismiss();
                    Toast.makeText(context, "Failed to remove", Toast.LENGTH_SHORT).show();
                }) {

            @Override
            protected Map<String, String> getParams() {
                HashMap<String, String> map = new HashMap<>();
                map.put("id", id);
                return map;
            }
        };

        RequestQueue q = Volley.newRequestQueue(context);
        q.add(req);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        CircleImageView imgStudent;
        TextView txtName, txtEmail, txtNumber, txtAddress, txtAadhar,
                txtDomain, txtRoomType, txtPaymentMode, txtSeatNo, txtDate, tvSeatName;
        Button btnCall, btnRemove;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            imgStudent = itemView.findViewById(R.id.imgStudent);
            txtName = itemView.findViewById(R.id.txtName);
            txtEmail = itemView.findViewById(R.id.txtEmail);
            txtNumber = itemView.findViewById(R.id.txtNumber);
            txtAddress = itemView.findViewById(R.id.txtAddress);
            txtAadhar = itemView.findViewById(R.id.txtAadhar);
            txtDomain = itemView.findViewById(R.id.txtDomain);
            txtRoomType = itemView.findViewById(R.id.txtRoomType);
            txtPaymentMode = itemView.findViewById(R.id.txtPaymentMode);
            txtSeatNo = itemView.findViewById(R.id.txtSeatNo);
            txtDate = itemView.findViewById(R.id.txtDate);
            btnCall = itemView.findViewById(R.id.btnCall);
            btnRemove = itemView.findViewById(R.id.btnRemove);
            tvSeatName = itemView.findViewById(R.id.tvSeatName);
        }
    }

    // ---------- SEARCH FILTER ----------
    @Override
    public Filter getFilter() {
        return searchFilter;
    }

    private final Filter searchFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {

            ArrayList<PojoStudentDataAll> filtered = new ArrayList<>();
            String q = constraint.toString().toLowerCase().trim();

            if (q.isEmpty()) {
                filtered = new ArrayList<>(fullList);
            } else {
                for (PojoStudentDataAll s : fullList) {
                    if (s.getName().toLowerCase().contains(q) ||
                            s.getEmail().toLowerCase().contains(q) ||
                            s.getNumber().toLowerCase().contains(q) ||
                            s.getSetNo().toLowerCase().contains(q) ||
                            s.getUsername().toLowerCase().contains(q)) {
                        filtered.add(s);
                    }
                }
            }

            FilterResults results = new FilterResults();
            results.values = filtered;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            list.clear();
            list.addAll((ArrayList<PojoStudentDataAll>) results.values);
            notifyDataSetChanged();
        }
    };
}
