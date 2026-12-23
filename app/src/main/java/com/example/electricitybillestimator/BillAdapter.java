package com.example.electricitybillestimator;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;

public class BillAdapter extends ArrayAdapter<BillModel> {

    public BillAdapter(Context context, ArrayList<BillModel> bills) {
        super(context, 0, bills);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item_bill, parent, false);
        }

        BillModel bill = getItem(position);
        TextView tvMonth = convertView.findViewById(R.id.tvItemMonth);
        TextView tvFinalCost = convertView.findViewById(R.id.tvItemFinalCost);

        if (bill != null) {
            tvMonth.setText(bill.getMonth());
            tvFinalCost.setText(String.format(Locale.US, "RM %.2f", bill.getFinalCost()));
        }

        return convertView;
    }
}