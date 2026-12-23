package com.example.electricitybillestimator;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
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

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnit;
    private SeekBar seekBarRebate;
    private TextView tvRebateLabel, tvTotalCharges, tvFinalCost;
    private Button btnCalculate, btnViewList, btnAbout;
    private DatabaseHelper dbHelper;
    private int selectedRebate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnit = findViewById(R.id.etUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateLabel = findViewById(R.id.tvRebateLabel);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewList = findViewById(R.id.btnViewList);
        btnAbout = findViewById(R.id.btnAbout);

        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(adapter);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedRebate = progress;
                tvRebateLabel.setText("Rebate Percentage: " + selectedRebate + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAndSave();
            }
        });

        btnViewList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, HistoryActivity.class));
            }
        });

        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AboutActivity.class));
            }
        });
    }

    private void calculateAndSave() {
        String unitStr = etUnit.getText().toString().trim();

        if (unitStr.isEmpty()) {
            etUnit.setError("Please enter electricity unit used");
            etUnit.requestFocus();
            Toast.makeText(this, "Error: Unit input cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        double unit;
        try {
            unit = Double.parseDouble(unitStr);
        } catch (NumberFormatException e) {
            etUnit.setError("Invalid number format");
            etUnit.requestFocus();
            return;
        }

        if (unit < 1 || unit > 1000) {
            etUnit.setError("Unit must be between 1 and 1000 kWh");
            etUnit.requestFocus();
            Toast.makeText(this, "Error: Enter a value from 1 to 1000 kWh", Toast.LENGTH_SHORT).show();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        double totalCharges = DatabaseHelper.calculateCharges(unit);
        double finalCost = totalCharges - (totalCharges * (selectedRebate / 100.0));

        tvTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.US, "Final Cost After Rebate: RM %.2f", finalCost));

        boolean inserted = dbHelper.insertBill(month, unit, totalCharges, selectedRebate, finalCost);
        if (inserted) {
            Toast.makeText(this, "Bill calculated and saved successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save record to database", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        } else if (id == R.id.menu_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}