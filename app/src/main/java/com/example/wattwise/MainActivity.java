package com.example.wattwise;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekBarRebate;
    TextView tvRebate;
    TextView tvTotalCharges;
    TextView tvFinalCost;
    Button btnCalculate;
    Button btnHistory;
    DataHelper dbHelper; // 2.1 Added database variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        dbHelper = new DataHelper(this); // 2.2 Initialized the database

        // Window insets
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnHistory = findViewById(R.id.btnHistory);

        Button btnAbout = findViewById(R.id.btnAbout);
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        // Configure rebate slider
        seekBarRebate.setMax(5);
        seekBarRebate.setEnabled(true);

        tvRebate.setText(seekBarRebate.getProgress() + "%");

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        tvRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        // Calculate button
        btnCalculate.setOnClickListener(v -> calculateBill());

        // History button
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
    }

    // Electricity bill calculation
    private void calculateBill() {

        String unitsText = etUnits.getText().toString().trim();

        // Check empty input
        if (unitsText.isEmpty()) {
            etUnits.setError("Please enter electricity units");
            etUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            return;
        }

        // Validate electricity usage
        if (units < 1 || units > 1000) {
            etUnits.setError("Enter units between 1 and 1000");
            etUnits.requestFocus();
            return;
        }

        // Get selected month
        String month = spinnerMonth.getSelectedItem().toString();

        // Get rebate percentage
        int rebate = seekBarRebate.getProgress();

        double totalCharges;

        // First 200 kWh
        if (units <= 200) {
            totalCharges = units * 0.218;
        }
        // Next 100 kWh
        else if (units <= 300) {
            totalCharges = (200 * 0.218) + ((units - 200) * 0.334);
        }
        // Next 300 kWh
        else if (units <= 600) {
            totalCharges = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        }
        // Next 300 kWh
        else {
            totalCharges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }

        // Calculate rebate
        double rebateAmount = totalCharges * rebate / 100.0;

        // Calculate final cost
        double finalCost = totalCharges - rebateAmount;

        // Display total charges
        tvTotalCharges.setText(
                String.format(Locale.US,
                        "Total Charges: RM %.2f", totalCharges)
        );

        // Display final cost
        tvFinalCost.setText(
                String.format(Locale.US,
                        "Final Cost: RM %.2f", finalCost)
        );

        // 2.3 Save bill into SQLite database
        long result = dbHelper.insertBill(
                month,
                units,
                totalCharges,
                rebate,
                finalCost
        );

        if (result != -1) {
            Toast.makeText(
                    this,
                    "Bill calculated and saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();
        } else {
            Toast.makeText(
                    this,
                    "Unable to save bill.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}