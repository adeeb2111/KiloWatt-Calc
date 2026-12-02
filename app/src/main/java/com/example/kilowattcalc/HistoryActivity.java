package com.example.kilowattcalc;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private DatabaseHelper dbHelper;
    private ArrayList<BillModel> billList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        Toolbar toolbar = findViewById(R.id.toolbarHistory);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        listViewBills = findViewById(R.id.listViewBills);
        TextView tvEmpty = findViewById(R.id.tvEmpty);
        listViewBills.setEmptyView(tvEmpty);

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            BillModel selectedBill = billList.get(position);
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("BILL_ID", selectedBill.getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        billList = dbHelper.getAllBills();
        ArrayAdapter<BillModel> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );
        listViewBills.setAdapter(adapter);
    }
}
