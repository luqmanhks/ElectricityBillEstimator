package com.example.electricitybillestimator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private TextView tvEmpty;
    private DatabaseHelper dbHelper;
    private ArrayList<BillModel> billList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Saved Monthly Bills");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        listViewBills = findViewById(R.id.listViewBills);
        tvEmpty = findViewById(R.id.tvEmpty);
        dbHelper = new DatabaseHelper(this);

        listViewBills.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                BillModel selectedBill = billList.get(position);
                Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
                intent.putExtra("BILL_ID", selectedBill.getId());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        billList = dbHelper.getAllBills();
        if (billList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);
            BillAdapter adapter = new BillAdapter(this, billList);
            listViewBills.setAdapter(adapter);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}