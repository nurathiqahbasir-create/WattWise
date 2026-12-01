package com.example.wattwise;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    Button btnBackHistory;

    DataHelper dbHelper;

    ArrayList<String> billList;
    ArrayList<Integer> billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Connect XML components
        listViewBills = findViewById(R.id.listViewBills);
        btnBackHistory = findViewById(R.id.btnBackHistory);

        // Connect database
        dbHelper = new DataHelper(this);

        // Load saved bills
        loadBills();

        // Open specific bill details when an item is clicked
        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            int selectedBillId = billIds.get(position);

            Intent intent = new Intent(HistoryActivity.this, BillDetailsActivity.class);
            intent.putExtra("BILL_ID", selectedBillId);

            startActivity(intent);
        });

        // Back button
        btnBackHistory.setOnClickListener(v -> finish());
    }

    private void loadBills() {

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        Cursor cursor = dbHelper.getAllBills();

        if (cursor.moveToFirst()) {

            do {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_ID));

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_FINAL));

                // Display only month and final cost
                String display = String.format(
                        Locale.US,
                        "%s     -     RM %.2f",
                        month,
                        finalCost
                );

                billList.add(display);
                billIds.add(id);

            } while (cursor.moveToNext());
        }

        cursor.close();

        // Display data in ListView
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);

        if (billList.isEmpty()) {
            Toast.makeText(
                    this,
                    "No saved bills yet.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null) {
            loadBills();
        }
    }
}