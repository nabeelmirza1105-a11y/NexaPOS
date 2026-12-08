package com.example.nexapos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import org.json.JSONArray;

import androidx.appcompat.app.AppCompatActivity;

/** Required Nexa POS dashboard: five modules in a two-column GridLayout. */
public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        UiInsets.apply(this);
        findViewById(R.id.btnProducts).setOnClickListener(v -> open(ProductsActivity.class));
        findViewById(R.id.btnCustomers).setOnClickListener(v -> open(CustomersActivity.class));
        findViewById(R.id.btnSale).setOnClickListener(v -> open(SaleActivity.class));
        findViewById(R.id.btnPurchase).setOnClickListener(v -> open(PurchaseActivity.class));
        findViewById(R.id.btnReports).setOnClickListener(v -> open(ReportsActivity.class));
    }

    private void open(Class<?> screen) {
        startActivity(new Intent(MainActivity.this, screen));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Same dashboard, but the two counters now come from the server.
        ApiClient.getQuiet(this, "products.php", body -> showCount(R.id.tvProductCount,
                R.string.dashboard_products_count, body));
        ApiClient.getQuiet(this, "sales.php", body -> showCount(R.id.tvSaleCount,
                R.string.dashboard_sales_count, body));
    }

    private void showCount(int viewId, int formatId, String body) {
        try {
            ((TextView) findViewById(viewId)).setText(getString(formatId, new JSONArray(body).length()));
        } catch (Exception ignored) { }
    }
}
