package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spMonth;
    private TextInputLayout tilUnits;
    private TextInputEditText etUnits;
    private SeekBar sbRebate;
    private TextView tvRebate, tvTotal, tvFinal;
    private View cardResult;

    private DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        InsetsHelper.apply(this);

        db = new DBHelper(this);

        spMonth = findViewById(R.id.spMonth);
        tilUnits = findViewById(R.id.tilUnits);
        etUnits = findViewById(R.id.etUnits);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        cardResult = findViewById(R.id.cardResult);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMonth.setAdapter(adapter);

        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                tvRebate.setText(getString(R.string.rebate_label, p));
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
        tvRebate.setText(getString(R.string.rebate_label, 0));

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate());
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        findViewById(R.id.btnHistory).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnAbout).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }

    /** Returns units (1-1000) or -1 when the input is invalid (error is shown). */
    private int readUnits() {
        String s = etUnits.getText() == null ? "" : etUnits.getText().toString().trim();
        tilUnits.setError(null);
        if (s.isEmpty()) {
            tilUnits.setError(getString(R.string.err_empty));
            return -1;
        }
        int units;
        try {
            units = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            tilUnits.setError(getString(R.string.err_number));
            return -1;
        }
        if (units < 1 || units > 1000) {
            tilUnits.setError(getString(R.string.err_range));
            return -1;
        }
        return units;
    }

    private boolean calculate() {
        int units = readUnits();
        if (units < 0) {
            cardResult.setVisibility(View.GONE);
            return false;
        }
        int rebate = sbRebate.getProgress();
        double total = BillCalculator.totalCharges(units);
        double fin = BillCalculator.finalCost(total, rebate);

        tvTotal.setText(String.format(Locale.US, "RM %.2f", total));
        tvFinal.setText(String.format(Locale.US, "RM %.2f", fin));
        cardResult.setVisibility(View.VISIBLE);
        return true;
    }

    private void save() {
        if (!calculate()) return;   // always save what is currently on screen

        int units = Integer.parseInt(etUnits.getText().toString().trim());
        int rebate = sbRebate.getProgress();
        double total = BillCalculator.totalCharges(units);
        double fin = BillCalculator.finalCost(total, rebate);

        Bill b = new Bill(0, spMonth.getSelectedItem().toString(),
                spMonth.getSelectedItemPosition(), units, rebate, total, fin);
        long id = db.insert(b);
        if (id > 0) {
            Toast.makeText(this, R.string.saved_ok, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.saved_fail, Toast.LENGTH_SHORT).show();
        }
    }
}