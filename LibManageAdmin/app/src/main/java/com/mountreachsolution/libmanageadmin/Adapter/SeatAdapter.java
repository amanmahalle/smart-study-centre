package com.mountreachsolution.libmanageadmin.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.mountreachsolution.libmanageadmin.R;

import java.util.ArrayList;
import java.util.List;

public class SeatAdapter extends BaseAdapter {

    private final Context context;
    private final List<Integer> seatList;
    private List<Integer> bookedSeats = new ArrayList<>();
    private int selectedSeat = -1;

    // NEW CONSTRUCTOR (3 parameters)
    public SeatAdapter(Context context, int totalSeats, List<Integer> bookedSeats) {
        this.context = context;
        this.bookedSeats = bookedSeats;

        seatList = new ArrayList<>();
        for (int i = 1; i <= totalSeats; i++) {
            seatList.add(i);
        }
    }

    // OLD constructor (optional, in case needed)
    public SeatAdapter(Context context, int totalSeats) {
        this(context, totalSeats, new ArrayList<>());
    }

    public int getSelectedSeat() {
        return selectedSeat;
    }

    @Override
    public int getCount() { return seatList.size(); }

    @Override
    public Object getItem(int position) { return seatList.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View view = LayoutInflater.from(context).inflate(R.layout.seat_item, parent, false);
        TextView tv = view.findViewById(R.id.tvSeat);

        int seatNo = seatList.get(position);
        tv.setText(String.valueOf(seatNo));

        // BOOKED → RED
        if (bookedSeats.contains(seatNo)) {
            tv.setBackgroundColor(Color.RED);
            tv.setEnabled(false);
            return view;
        }

        // SELECTED → YELLOW
        if (selectedSeat == seatNo) {
            tv.setBackgroundColor(Color.parseColor("#FFC107"));
        } else {
            // AVAILABLE → GREEN
            tv.setBackgroundColor(Color.parseColor("#4CAF50"));
        }

        tv.setOnClickListener(v -> {
            selectedSeat = seatNo;
            notifyDataSetChanged();
        });

        return view;
    }
}

