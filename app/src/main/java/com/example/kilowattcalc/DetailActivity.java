package com.example.kilowattcalc;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class DetailActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int billId;
    private int editRebate = 0;

    private TextView tvDetailSummary, tvEditRebateLabel;
    private Spinner spinnerEditMonth;
    private EditText etEditUnits;
    private SeekBar seekBarEditRebate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Toolbar toolbar = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        tvDetailSummary = findViewById(R.id.tvDetailSummary);
        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        etEditUnits = findViewById(R.id.etEditUnits);
        tvEditRebateLabel = findViewById(R.id.tvEditRebateLabel);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        loadBillDetails();

        seekBarEditRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                editRebate = progress;
                tvEditRebateLabel.setText("Rebate: " + editRebate + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadBillDetails() {
        BillModel bill = dbHelper.getBillById(billId);
        if (bill == null) {
            finish();
            return;
        }

        String summary = "Month: " + bill.getMonth() + "\n" +
                "Electricity Used: " + bill.getUnits() + " kWh\n" +
                "Total Charges: RM " + String.format("%.2f", bill.getTotalCharges()) + "\n" +
                "Rebate Applied: " + (int) bill.getRebate() + "%\n" +
                "Final Cost: RM " + String.format("%.2f", bill.getFinalCost());
        tvDetailSummary.setText(summary);

        ArrayAdapter adapter = (ArrayAdapter) spinnerEditMonth.getAdapter();
        int pos = adapter.getPosition(bill.getMonth());
        spinnerEditMonth.setSelection(pos);

        etEditUnits.setText(String.valueOf(bill.getUnits()));
        editRebate = (int) bill.getRebate();
        seekBarEditRebate.setProgress(editRebate);
        tvEditRebateLabel.setText("Rebate: " + editRebate + "%");
    }

    private void updateRecord() {
        String unitStr = etEditUnits.getText().toString().trim();
        if (unitStr.isEmpty()) {
            etEditUnits.setError("Please enter electricity units");
            return;
        }
        int units = Integer.parseInt(unitStr);
        if (units < 1 || units > 1000) {
            etEditUnits.setError("Units must be between 1 and 1000 kWh");
            return;
        }

        String month = spinnerEditMonth.getSelectedItem().toString();
        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, editRebate);

        if (dbHelper.updateBill(billId, month, units, totalCharges, editRebate, finalCost)) {
            Toast.makeText(this, "Record updated successfully!", Toast.LENGTH_SHORT).show();
            loadBillDetails();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill Record")
                .setMessage("Are you sure you want to delete this record permanently?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteBill(billId)) {
                        Toast.makeText(this, "Record deleted!", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
