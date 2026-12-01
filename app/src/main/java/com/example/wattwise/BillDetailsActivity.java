package com.example.wattwise;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BillDetailsActivity extends AppCompatActivity {

    TextView tvDetailMonth, tvDetailUnits;
    TextView tvDetailTotal, tvDetailRebate, tvDetailFinal;
    Button btnBackDetails;
    Button btnEditBill, btnDeleteBill;

    DataHelper dbHelper;
    int billId = -1; // Made this a class variable so onResume can access it

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);
        btnBackDetails = findViewById(R.id.btnBackDetails);
        btnEditBill = findViewById(R.id.btnEditBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);

        dbHelper = new DataHelper(this);

        // Assign to the class variable
        billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId != -1) {
            loadBillDetails(billId);
        } else {
            Toast.makeText(this, "Bill not found.", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnBackDetails.setOnClickListener(v -> finish());

        btnEditBill.setOnClickListener(v -> {
            Intent intent = new Intent(
                    BillDetailsActivity.this,
                    EditBillActivity.class
            );

            intent.putExtra("BILL_ID", billId);
            startActivity(intent);
        });

        btnDeleteBill.setOnClickListener(v -> {
            new AlertDialog.Builder(BillDetailsActivity.this)
                    .setTitle("Delete Bill")
                    .setMessage("Are you sure you want to delete this bill?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        int result = dbHelper.deleteBill(billId);

                        if (result > 0) {
                            Toast.makeText(
                                    BillDetailsActivity.this,
                                    "Bill deleted successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            finish();
                        } else {
                            Toast.makeText(
                                    BillDetailsActivity.this,
                                    "Unable to delete bill.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    // Refresh bill details when returning from Edit screen
    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null && billId != -1) {
            loadBillDetails(billId);
        }
    }

    private void loadBillDetails(int billId) {

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor.moveToFirst()) {

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH));

            int units = cursor.getInt(
                    cursor.getColumnIndexOrThrow(DataHelper.COL_UNITS));

            double total = cursor.getDouble(
                    cursor.getColumnIndexOrThrow(DataHelper.COL_TOTAL));

            int rebate = cursor.getInt(
                    cursor.getColumnIndexOrThrow(DataHelper.COL_REBATE));

            double finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow(DataHelper.COL_FINAL));

            tvDetailMonth.setText("Month: " + month);
            tvDetailUnits.setText("Units Used: " + units + " kWh");
            tvDetailTotal.setText(String.format("Total Charges: RM %.2f", total));
            tvDetailRebate.setText("Rebate: " + rebate + "%");
            tvDetailFinal.setText(String.format("Final Cost: RM %.2f", finalCost));

        } else {
            Toast.makeText(this, "Bill not found.", Toast.LENGTH_SHORT).show();
            finish();
        }

        cursor.close();
    }
}