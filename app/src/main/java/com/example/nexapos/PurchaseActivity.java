package com.example.nexapos;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ToggleButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class PurchaseActivity extends AppCompatActivity {
    private Spinner productSpinner;
    private EditText quantityInput, priceInput;
    private ToggleButton paidToggle;
    private TextView totalLabel;
    private final ArrayList<Product> products = new ArrayList<>();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_purchase);
        UiInsets.apply(this);
        productSpinner = findViewById(R.id.spPurchaseProduct);
        quantityInput = findViewById(R.id.etPurchaseQuantity);
        priceInput = findViewById(R.id.etPurchasePrice);
        paidToggle = findViewById(R.id.tbPaid);
        totalLabel = findViewById(R.id.tvPurchaseTotal);
        productSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Product product = selectedProduct();
                priceInput.setText(product == null ? "" : String.valueOf(product.getPurchasePrice()));
                updatePreview();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { priceInput.setText(""); }
        });
        TextWatcher watch = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updatePreview(); }
            @Override public void afterTextChanged(Editable s) { }
        };
        quantityInput.addTextChangedListener(watch);
        priceInput.addTextChangedListener(watch);
        findViewById(R.id.btnCompletePurchase).setOnClickListener(v -> completePurchase());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        totalLabel.setText(getString(R.string.money_value, 0.0));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    /** GET products.php and fill the Product Spinner. */
    private void loadProducts() {
        ApiClient.get(this, "products.php", body -> {
            try {
                JSONArray array = new JSONArray(body);
                String previous = productSpinner.getSelectedItem() == null ? "" : productSpinner.getSelectedItem().toString();
                products.clear();
                ArrayList<String> names = new ArrayList<>();
                names.add(getString(R.string.no_products_spinner));
                for (int i = 0; i < array.length(); i++) {
                    Product product = Product.fromJson(array.getJSONObject(i));
                    products.add(product);
                    names.add(product.getName());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item, names);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                productSpinner.setAdapter(adapter);
                productSpinner.setSelection(Math.max(names.indexOf(previous), 0));
            } catch (Exception exception) {
                message(getString(R.string.error_bad_response));
            }
        });
    }

    private Product selectedProduct() {
        int position = productSpinner.getSelectedItemPosition();
        if (position <= 0 || position > products.size()) { return null; }
        return products.get(position - 1);
    }

    private void updatePreview() {
        try {
            int qty = Integer.parseInt(quantityInput.getText().toString().trim());
            double price = Double.parseDouble(priceInput.getText().toString().trim());
            double total = qty > 0 && Double.isFinite(price) && price >= 0 ? qty * price : 0.0;
            totalLabel.setText(getString(R.string.money_value, total));
        } catch (NumberFormatException exception) {
            totalLabel.setText(getString(R.string.money_value, 0.0));
        }
    }

    private void completePurchase() {
        Product product = selectedProduct();
        if (product == null) { message(getString(R.string.error_missing_product)); return; }
        String quantityText = quantityInput.getText().toString().trim();
        String priceText = priceInput.getText().toString().trim();
        if (quantityText.isEmpty() || priceText.isEmpty()) {
            message(getString(R.string.error_required)); return;
        }
        try {
            int qty = Integer.parseInt(quantityText);
            double price = Double.parseDouble(priceText);
            if (qty <= 0) { message(getString(R.string.error_positive_quantity)); return; }
            if (!Double.isFinite(price) || price < 0) {
                message(getString(R.string.error_invalid_number)); return;
            }
            double total = qty * price;
            if (!Double.isFinite(total)) {
                message(getString(R.string.error_invalid_number));
                return;
            }
            String status = getString(paidToggle.isChecked()
                    ? R.string.payment_paid : R.string.payment_unpaid);
            totalLabel.setText(getString(R.string.money_value, total));
            Map<String, String> params = new HashMap<>();
            params.put("product_name", product.getName());
            params.put("quantity", String.valueOf(qty));
            params.put("price", String.valueOf(price));
            params.put("total", String.format(Locale.US, "%.2f", total));
            params.put("payment_status", status);
            ApiClient.post(this, "purchases.php", params, body -> {
                message(ApiClient.messageOf(this, body));
                if (ApiClient.isSuccess(body)) {
                    quantityInput.setText("");
                    totalLabel.setText(getString(R.string.money_value, total));
                    loadProducts();  // Stock and purchase price changed on the server.
                }
            });
        } catch (NumberFormatException exception) {
            message(getString(R.string.error_invalid_number));
        }
    }

    private void message(String text) { Toast.makeText(this, text, Toast.LENGTH_SHORT).show(); }
}
