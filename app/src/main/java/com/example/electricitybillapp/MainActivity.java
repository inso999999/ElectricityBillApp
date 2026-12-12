package com.example.electricitybillapp;

import android.content.Intent;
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
import androidx.appcompat.app.AppCompatDelegate;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnit;
    private SeekBar seekBarRebate;
    private TextView tvRebateValue, tvTotalCharges, tvFinalCost;
    private DatabaseHelper dbHelper;
    private int selectedRebate = 0;

    private final String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Force Light Mode
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        setContentView(R.layout.activity_main);
        setTitle("Electricity Bill Calculator");

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnit = findViewById(R.id.etUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        dbHelper = new DatabaseHelper(this);

        // SPINNER SETUP
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        // This line makes it open as a popup list so you can click it easily
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        // SEEKBAR SETUP
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedRebate = progress;
                tvRebateValue.setText("Rebate: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // CALCULATE BUTTON
        Button btnCalculate = findViewById(R.id.btnCalculate);
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAndSave();
            }
        });

        // VIEW LIST BUTTON
        Button btnViewList = findViewById(R.id.btnViewList);
        btnViewList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, BillListActivity.class));
            }
        });

        // ABOUT BUTTON
        Button btnAbout = findViewById(R.id.btnAbout);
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
            Toast.makeText(this, "Please enter electricity units", Toast.LENGTH_SHORT).show();
            return;
        }

        int unit;
        try {
            unit = Integer.parseInt(unitStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (unit < 1 || unit > 1000) {
            Toast.makeText(this, "Units must be between 1 and 1000", Toast.LENGTH_LONG).show();
            return;
        }

        double total = calculateTotalCharges(unit);
        double rebateAmount = total * selectedRebate / 100.0;
        double finalCost = total - rebateAmount;

        tvTotalCharges.setText(String.format("Total Charges: RM %.2f", total));
        tvFinalCost.setText(String.format("Final Cost: RM %.2f", finalCost));

        String month = months[spinnerMonth.getSelectedItemPosition()];
        dbHelper.insertBill(month, unit, total, selectedRebate, finalCost);
        Toast.makeText(this, "Record saved successfully!", Toast.LENGTH_SHORT).show();
    }

    private double calculateTotalCharges(int unit) {
        double total = 0;
        if (unit <= 200) {
            total = unit * 0.218;
        } else if (unit <= 300) {
            total = 200 * 0.218 + (unit - 200) * 0.334;
        } else if (unit <= 600) {
            total = 200 * 0.218 + 100 * 0.334 + (unit - 300) * 0.516;
        } else {
            total = 200 * 0.218 + 100 * 0.334 + 300 * 0.516 + (unit - 600) * 0.546;
        }
        return total;
    }
}