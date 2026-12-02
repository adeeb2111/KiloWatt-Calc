package com.example.kilowattcalc;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;
    private TextView tvRebateLabel, tvTotalCharges, tvFinalCost;
    private DatabaseHelper dbHelper;
    private int rebateValue = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        dbHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateLabel = findViewById(R.id.tvRebateLabel);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnAbout = findViewById(R.id.btnAbout);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebateValue = progress;
                tvRebateLabel.setText("Rebate Percentage: " + rebateValue + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnCalculate.setOnClickListener(v -> processCalculation());

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }

    private void processCalculation() {
        String unitStr = etUnits.getText().toString().trim();

        if (unitStr.isEmpty()) {
            etUnits.setError("Please enter electricity units (kWh)");
            etUnits.requestFocus();
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid number format");
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, rebateValue);

        tvTotalCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format("Final Cost (After Rebate): RM %.2f", finalCost));

        boolean inserted = dbHelper.insertBill(month, units, totalCharges, rebateValue, finalCost);
        if (inserted) {
            Toast.makeText(this, "Bill calculated and saved to database!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error saving data!", Toast.LENGTH_SHORT).show();
        }
    }
}
