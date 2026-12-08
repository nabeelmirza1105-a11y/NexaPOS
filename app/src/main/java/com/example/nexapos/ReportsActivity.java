package com.example.nexapos;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.util.ArrayList;

public class ReportsActivity extends AppCompatActivity {
    private Spinner reportSpinner;
    private TextView totalText, emptyText;
    private ArrayAdapter<String> reportAdapter;
    private final ArrayList<String> lines = new ArrayList<>();
    private int requestCounter = 0;  // Ignores late replies from an older selection.

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_reports);
        UiInsets.apply(this);
        reportSpinner = findViewById(R.id.spReportType);
        totalText = findViewById(R.id.tvReportTotal);
        emptyText = findViewById(R.id.tvEmpty);
        ListView list = findViewById(R.id.listReports);
        reportAdapter = new ArrayAdapter<>(this, R.layout.row_report, R.id.text1, lines);
        list.setAdapter(reportAdapter);
        reportSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { refresh(); }
            @Override public void onNothingSelected(AdapterView<?> parent) { refresh(); }
        });
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    /** GET the selected report from the API, then total it by looping in Java. */
    private void refresh() {
        final int report = reportSpinner.getSelectedItemPosition();
        final int ticket = ++requestCounter;
        String file = report == 1 ? "purchases.php" : report == 2 ? "products.php" : "sales.php";
        ApiClient.get(this, file, body -> {
            if (ticket != requestCounter) { return; }
            try {
                JSONArray array = new JSONArray(body);
                lines.clear();
                double amount = 0;
                for (int i = 0; i < array.length(); i++) {
                    if (report == 1) {
                        PurchaseRecord record = PurchaseRecord.fromJson(array.getJSONObject(i));
                        lines.add(record.toString());
                        amount += record.getTotal();
                    } else if (report == 2) {
                        Product product = Product.fromJson(array.getJSONObject(i));
                        double value = product.getQuantity() * product.getPurchasePrice();
                        lines.add(getString(R.string.stock_report_row, product.getName(),
                                product.getQuantity(), getString(R.string.money_value, value)));
                        amount += value;
                    } else {
                        SaleRecord record = SaleRecord.fromJson(array.getJSONObject(i));
                        lines.add(record.toString());
                        amount += record.getTotal();
                    }
                }
                reportAdapter.notifyDataSetChanged();
                emptyText.setVisibility(lines.isEmpty() ? View.VISIBLE : View.GONE);
                totalText.setText(getString(R.string.money_value, amount));
            } catch (Exception exception) {
                Toast.makeText(this, R.string.error_bad_response, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
