package com.example.wattwise;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditBillActivity extends AppCompatActivity {

    Spinner spinnerEditMonth;
    EditText etEditUnits;
    SeekBar seekBarEditRebate;
    TextView tvEditRebate;
    Button btnUpdateBill, btnCancelEdit;

    DataHelper dbHelper;
    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        etEditUnits = findViewById(R.id.etEditUnits);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);
        tvEditRebate = findViewById(R.id.tvEditRebate);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);

        dbHelper = new DataHelper(this);

        billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId == -1) {
            Toast.makeText(this, "Bill not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadBill();

        seekBarEditRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar,
                                                  int progress,
                                                  boolean fromUser) {
                        tvEditRebate.setText("Rebate: " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        btnUpdateBill.setOnClickListener(v -> updateBill());

        btnCancelEdit.setOnClickListener(v -> finish());
    }

    private void loadBill() {

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor.moveToFirst()) {

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH));

            int units = cursor.getInt(
                    cursor.getColumnIndexOrThrow(DataHelper.COL_UNITS));

            int rebate = cursor.getInt(
                    cursor.getColumnIndexOrThrow(DataHelper.COL_REBATE));

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    getResources().getStringArray(R.array.months));

            adapter.setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item);

            spinnerEditMonth.setAdapter(adapter);

            for (int i = 0; i < adapter.getCount(); i++) {
                if (adapter.getItem(i).equals(month)) {
                    spinnerEditMonth.setSelection(i);
                    break;
                }
            }

            etEditUnits.setText(String.valueOf(units));
            seekBarEditRebate.setProgress(rebate);
            tvEditRebate.setText("Rebate: " + rebate + "%");

        } else {
            Toast.makeText(this, "Bill not found.", Toast.LENGTH_SHORT).show();
            finish();
        }

        cursor.close();
    }

    private void updateBill() {

        String month = spinnerEditMonth.getSelectedItem().toString();
        String unitsText = etEditUnits.getText().toString().trim();

        if (unitsText.isEmpty()) {
            etEditUnits.setError("Please enter electricity units");
            return;
        }

        int units = Integer.parseInt(unitsText);

        if (units < 1 || units > 1000) {
            etEditUnits.setError("Enter units between 1 and 1000");
            etEditUnits.requestFocus();
            return;
        }

        int rebate = seekBarEditRebate.getProgress();

        if (rebate < 0 || rebate > 5) {
            Toast.makeText(this, "Rebate must be between 0% and 5%",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Use the same tariff calculation as the main calculator.
        double totalCharges = calculateTotalCharges(units);
        double finalCost = totalCharges - (totalCharges * rebate / 100.0);

        int result = dbHelper.updateBill(
                billId, month, units, totalCharges, rebate, finalCost);

        if (result > 0) {
            Toast.makeText(this, "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Unable to update bill.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private double calculateTotalCharges(int units) {

        double totalCharges;

        if (units <= 200) {
            totalCharges = units * 0.218;
        }
        else if (units <= 300) {
            totalCharges = (200 * 0.218) + ((units - 200) * 0.334);
        }
        else if (units <= 600) {
            totalCharges = (200 * 0.218) + (100 * 0.334)
                    + ((units - 300) * 0.516);
        }
        else {
            totalCharges = (200 * 0.218) + (100 * 0.334)
                    + (300 * 0.516) + ((units - 600) * 0.546);
        }

        return totalCharges;
    }
}