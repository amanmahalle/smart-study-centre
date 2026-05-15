package com.mountreachsolution.libmanageadmin.Adapter;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.mountreachsolution.libmanageadmin.POJO.PaymentModel;
import com.mountreachsolution.libmanageadmin.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.ViewHolder> implements Filterable {

    Context context;
    List<PaymentModel> list;
    List<PaymentModel> fullList;

    public PaymentAdapter(Context context, List<PaymentModel> list) {
        this.context = context;
        this.list = list;
        this.fullList = new ArrayList<>(list);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.payment_row, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        PaymentModel p = list.get(position);

        holder.tvName.setText("Name: " + p.getName());
        holder.tvEmail.setText("Email: " + p.getEmail());
        holder.tvContact.setText("Contact: " + p.getContact());
        holder.tvMembership.setText("Membership: " + p.getMemberhip());
        holder.tvDueDate.setText("Due Date: " + p.getDeudate());
        holder.tvAmount.setText("Amount: ₹" + p.getAmount());
        holder.tvStatus.setText("Status: " + p.getPaymentstatus());

        holder.btnDownload.setOnClickListener(v -> saveCardAsImage(holder.itemView, p.getName()));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // -------- SEARCH FILTER ----------
    @Override
    public Filter getFilter() {
        return paymentFilter;
    }

    private final Filter paymentFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {

            List<PaymentModel> filtered = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                filtered.addAll(fullList);
            } else {
                String key = constraint.toString().toLowerCase().trim();

                for (PaymentModel item : fullList) {

                    if (item.getName().toLowerCase().contains(key) ||
                            item.getEmail().toLowerCase().contains(key)) {

                        filtered.add(item);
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
            list.addAll((List<PaymentModel>) results.values);
            notifyDataSetChanged();
        }
    };

    // -------- SAVE IMAGE ----------
    private void saveCardAsImage(View view, String fileName) {

        view.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());

        Bitmap bitmap = Bitmap.createBitmap(view.getMeasuredWidth(), view.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        view.draw(new android.graphics.Canvas(bitmap));

        OutputStream fos;

        try {

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {

                ContentResolver resolver = context.getContentResolver();
                ContentValues values = new ContentValues();

                values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName + ".jpg");
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Payments");

                Uri imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                fos = resolver.openOutputStream(imageUri);

            } else {

                String imagesDir = Environment
                        .getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                        .toString() + "/Payments";

                File dir = new File(imagesDir);
                if (!dir.exists()) dir.mkdirs();

                File image = new File(dir, fileName + ".jpg");
                fos = new FileOutputStream(image);
            }

            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            fos.flush();
            fos.close();

            Toast.makeText(context, "Bill saved in gallery", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvEmail, tvContact, tvMembership, tvDueDate, tvAmount, tvStatus;
        Button btnDownload;

        public ViewHolder(View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvContact = itemView.findViewById(R.id.tvContact);
            tvMembership = itemView.findViewById(R.id.tvMembership);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnDownload = itemView.findViewById(R.id.btnDownload);
        }
    }
}
