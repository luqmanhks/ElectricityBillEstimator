package com.example.electricitybillestimator;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private Spinner spinnerEditMonth;
    private EditText etEditUnit;
    private SeekBar seekBarEditRebate;
    private TextView tvEditRebateLabel, tvDetailTotalCharges, tvDetailFinalCost;
    private Button btnUpdate, btnDelete;
    private DatabaseHelper dbHelper;
    private int billId;
    private int editRebate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        etEditUnit = findViewById(R.id.etEditUnit);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);
        tvEditRebateLabel = findViewById(R.id.tvEditRebateLabel);
        tvDetailTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerEditMonth.setAdapter(adapter);

        billId = getIntent().getIntExtra("BILL_ID", -1);
        BillModel bill = dbHelper.getBillById(billId);

        if (bill != null) {
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(bill.getMonth())) {
                    spinnerEditMonth.setSelection(i);
                    break;
                }
            }
            etEditUnit.setText(String.valueOf(bill.getUnit()));
            editRebate = bill.getRebate();
            seekBarEditRebate.setProgress(editRebate);
            tvEditRebateLabel.setText("Rebate Percentage: " + editRebate + "%");
            tvDetailTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", bill.getTotalCharges()));
            tvDetailFinalCost.setText(String.format(Locale.US, "Final Cost After Rebate: RM %.2f", bill.getFinalCost()));
        }

        seekBarEditRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                editRebate = progress;
                tvEditRebateLabel.setText("Rebate Percentage: " + editRebate + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateRecord();
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete();
            }
        });
    }

    private void updateRecord() {
        String unitStr = etEditUnit.getText().toString().trim();
        if (unitStr.isEmpty()) {
            etEditUnit.setError("Please enter electricity unit used");
            etEditUnit.requestFocus();
            return;
        }

        double unit;
        try {
            unit = Double.parseDouble(unitStr);
        } catch (NumberFormatException e) {
            etEditUnit.setError("Invalid number format");
            return;
        }

        if (unit < 1 || unit > 1000) {
            etEditUnit.setError("Unit must be between 1 and 1000 kWh");
            etEditUnit.requestFocus();
            return;
        }

        String month = spinnerEditMonth.getSelectedItem().toString();
        double totalCharges = DatabaseHelper.calculateCharges(unit);
        double finalCost = totalCharges - (totalCharges * (editRebate / 100.0));

        boolean updated = dbHelper.updateBill(billId, month, unit, totalCharges, editRebate, finalCost);
        if (updated) {
            Toast.makeText(this, "Record updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update record", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this electricity bill record?")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (dbHelper.deleteBill(billId)) {
                            Toast.makeText(DetailActivity.this, "Record deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}