package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HistoryActivity extends AppCompatActivity {

    private ListView listView;
    private TextView tvEmpty;
    private DBHelper db;
    private List<Bill> bills = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        InsetsHelper.apply(this);

        db = new DBHelper(this);
        listView = findViewById(R.id.listView);
        tvEmpty = findViewById(R.id.tvEmpty);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra("id", bills.get(position).id);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();   // refresh after edit / delete
        loadData();
    }

    private void loadData() {
        bills = db.getAll();
        List<Map<String, String>> data = new ArrayList<>();
        for (Bill b : bills) {
            Map<String, String> row = new HashMap<>();
            row.put("month", b.month);
            row.put("final", String.format(Locale.US, "RM %.2f", b.finalCost));
            data.add(row);
        }
        SimpleAdapter adapter = new SimpleAdapter(this, data, R.layout.list_item,
                new String[]{"month", "final"},
                new int[]{R.id.tvItemMonth, R.id.tvItemFinal});
        listView.setAdapter(adapter);
        tvEmpty.setVisibility(bills.isEmpty() ? View.VISIBLE : View.GONE);
    }
}