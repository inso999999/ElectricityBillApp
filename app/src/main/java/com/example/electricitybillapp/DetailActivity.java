package com.example.electricitybillapp;

import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class DetailActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private BillRecord record;
    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Force Light Mode
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        setContentView(R.layout.activity_detail);
        setTitle("Bill Details");

        // SHOW BACK BUTTON
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        billId = getIntent().getIntExtra("bill_id", -1);

        if (billId == -1) {
            finish();
            return;
        }

        record = dbHelper.getBillById(billId);
        if (record == null) {
            finish();
            return;
        }

        TextView tvMonth = findViewById(R.id.tvDetailMonth);
        TextView tvUnit = findViewById(R.id.tvDetailUnit);
        TextView tvTotal = findViewById(R.id.tvDetailTotal);
        TextView tvRebate = findViewById(R.id.tvDetailRebate);
        TextView tvFinal = findViewById(R.id.tvDetailFinal);

        tvMonth.setText("Month: " + record.getMonth());
        tvUnit.setText("Units Used: " + record.getUnit() + " kWh");
        tvTotal.setText("Total Charges: RM " + String.format("%.2f", record.getTotalCharges()));
        tvRebate.setText("Rebate: " + (int) record.getRebate() + "%");
        tvFinal.setText("Final Cost: RM " + String.format("%.2f", record.getFinalCost()));

        Button btnEdit = findViewById(R.id.btnEdit);
        btnEdit.setOnClickListener(v -> showEditDialog());

        Button btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void showEditDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(record.getUnit()));

        new AlertDialog.Builder(this)
                .setTitle("Edit Units (1-1000)")
                .setView(input)
                .setPositiveButton("Update", (d, w) -> {
                    String s = input.getText().toString().trim();
                    if (s.isEmpty()) {
                        Toast.makeText(this, "Enter units", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int newUnit;
                    try {
                        newUnit = Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (newUnit < 1 || newUnit > 1000) {
                        Toast.makeText(this, "Units must be 1-1000", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double total = calcTotal(newUnit);
                    double finalCost = total - total * record.getRebate() / 100.0;
                    dbHelper.updateBill(billId, record.getMonth(), newUnit,
                            total, record.getRebate(), finalCost);

                    Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Yes", (d, w) -> {
                    dbHelper.deleteBill(billId);
                    Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private double calcTotal(int unit) {
        if (unit <= 200) return unit * 0.218;
        if (unit <= 300) return 200 * 0.218 + (unit - 200) * 0.334;
        if (unit <= 600) return 200 * 0.218 + 100 * 0.334 + (unit - 300) * 0.516;
        return 200 * 0.218 + 100 * 0.334 + 300 * 0.516 + (unit - 600) * 0.546;
    }
}