package com.mountreachsolution.libmanageadmin.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.mountreachsolution.libmanageadmin.POJO.PojoIssue;
import com.mountreachsolution.libmanageadmin.R;

import java.util.ArrayList;

public class IssueAdapter extends RecyclerView.Adapter<IssueAdapter.Holder> implements Filterable {

    Context context;
    public ArrayList<PojoIssue> list;
    public ArrayList<PojoIssue> fullList;

    public IssueAdapter(Context context, ArrayList<PojoIssue> list) {
        this.context = context;
        this.list = list;
        this.fullList = new ArrayList<>(list);
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_issue, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(Holder h, int pos) {
        PojoIssue p = list.get(pos);

        h.tName.setText(p.getName());
        h.tEmail.setText(p.getEmail());
        h.tDis.setText(p.getDis());


    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class Holder extends RecyclerView.ViewHolder {

        TextView tName, tEmail, tDis;
        ImageView img;

        public Holder(View itemView) {
            super(itemView);

            tName = itemView.findViewById(R.id.txtName);
            tEmail = itemView.findViewById(R.id.txtEmail);
            tDis = itemView.findViewById(R.id.txtDis);

        }
    }

    @Override
    public Filter getFilter() {
        return filter;
    }

    private Filter filter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence cs) {

            ArrayList<PojoIssue> filtered = new ArrayList<>();

            if (cs == null || cs.length() == 0) {
                filtered.addAll(fullList);
            } else {
                String key = cs.toString().toLowerCase();

                for (PojoIssue p : fullList) {
                    if (p.getName().toLowerCase().contains(key) ||
                            p.getEmail().toLowerCase().contains(key) ||
                            p.getDis().toLowerCase().contains(key)) {
                        filtered.add(p);
                    }
                }
            }

            FilterResults fr = new FilterResults();
            fr.values = filtered;
            return fr;
        }

        @Override
        protected void publishResults(CharSequence cs, FilterResults fr) {
            list.clear();
            list.addAll((ArrayList<PojoIssue>) fr.values);
            notifyDataSetChanged();
        }
    };
}
