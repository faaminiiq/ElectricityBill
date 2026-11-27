package com.example.electricitybill;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private Spinner spMonth;
    private TextInputLayout tilUnits;
    private TextInputEditText etUnits;
    private SeekBar sbRebate;
    private TextView tvRebate, tvTotal, tvFinal;

    private DBHelper db;
    private Bill bill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        InsetsHelper.apply(this);

        db = new DBHelper(this);
        bill = db.getById(getIntent().getIntExtra("id", -1));
        if (bill == null) {
            finish();
            return;
        }

        spMonth = findViewById(R.id.spMonth);
        tilUnits = findViewById(R.id.tilUnits);
        etUnits = findViewById(R.id.etUnits);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);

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

        showBill();

        findViewById(R.id.btnUpdate).setOnClickListener(v -> update());
        findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete());
    }

    private void showBill() {
        spMonth.setSelection(bill.monthIndex);
        etUnits.setText(String.valueOf(bill.units));
        sbRebate.setProgress((int) bill.rebate);
        tvRebate.setText(getString(R.string.rebate_label, (int) bill.rebate));
        tvTotal.setText(String.format(Locale.US, "RM %.2f", bill.total));
        tvFinal.setText(String.format(Locale.US, "RM %.2f", bill.finalCost));
    }

    private void update() {
        String s = etUnits.getText() == null ? "" : etUnits.getText().toString().trim();
        tilUnits.setError(null);
        int units;
        try {
            units = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            tilUnits.setError(getString(R.string.err_empty));
            return;
        }
        if (units < 1 || units > 1000) {
            tilUnits.setError(getString(R.string.err_range));
            return;
        }

        bill.month = spMonth.getSelectedItem().toString();
        bill.monthIndex = spMonth.getSelectedItemPosition();
        bill.units = units;
        bill.rebate = sbRebate.getProgress();
        bill.total = BillCalculator.totalCharges(units);
        bill.finalCost = BillCalculator.finalCost(bill.total, bill.rebate);

        db.update(bill);
        showBill();
        Toast.makeText(this, R.string.updated_ok, Toast.LENGTH_SHORT).show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_msg)
                .setPositiveButton(R.string.yes, (d, w) -> {
                    db.delete(bill.id);
                    Toast.makeText(this, R.string.deleted_ok, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
}