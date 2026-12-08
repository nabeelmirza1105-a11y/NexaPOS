package com.example.nexapos;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class SaleActivity extends AppCompatActivity {
    private static final int REQUEST_CUSTOMER = 21;
    private Spinner productSpinner;
    private EditText quantityInput;
    private RadioGroup paymentGroup;
    private SeekBar discountBar;
    private TextView priceLabel, discountLabel, totalLabel, customerLabel;
    private String selectedCustomer;
    private final ArrayList<Product> products = new ArrayList<>();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_sale);
        UiInsets.apply(this);
        productSpinner = findViewById(R.id.spSaleProduct);
        quantityInput = findViewById(R.id.etSaleQuantity);
        paymentGroup = findViewById(R.id.rgPaymentMethod);
        discountBar = findViewById(R.id.sbDiscount);
        priceLabel = findViewById(R.id.tvSalePrice);
        discountLabel = findViewById(R.id.tvDiscount);
        totalLabel = findViewById(R.id.tvSaleTotal);
        customerLabel = findViewById(R.id.tvSelectedCustomer);
        selectedCustomer = getString(R.string.no_customer_selected);
        productSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updatePrice();
                updatePreview();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { updatePrice(); }
        });
        quantityInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updatePreview(); }
            @Override public void afterTextChanged(Editable s) { }
        });
        discountBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                discountLabel.setText(getString(R.string.discount_value, progress));
                updatePreview();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        discountLabel.setText(getString(R.string.discount_value, 0));
        findViewById(R.id.btnCompleteSale).setOnClickListener(v -> completeSale());
        findViewById(R.id.btnSelectCustomer).setOnClickListener(v -> {
            Intent intent = new Intent(this, CustomersActivity.class);
            intent.putExtra(CustomersActivity.EXTRA_SELECT_MODE, true);
            startActivityForResult(intent, REQUEST_CUSTOMER);
        });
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
                String old = productSpinner.getSelectedItem() == null ? "" : productSpinner.getSelectedItem().toString();
                products.clear();
                ArrayList<String> names = new ArrayList<>();
                names.add(getString(R.string.no_products_spinner));
                for (int i = 0; i < array.length(); i++) {
                    Product product = Product.fromJson(array.getJSONObject(i));
                    products.add(product);
                    names.add(product.getName());
                }
                ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item, names);
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                productSpinner.setAdapter(spinnerAdapter);
                productSpinner.setSelection(Math.max(names.indexOf(old), 0));
                updatePrice();
                updatePreview();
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

    private void updatePrice() {
        Product product = selectedProduct();
        priceLabel.setText(getString(R.string.money_value,
                product == null ? 0.0 : product.getSalePrice()));
    }

    private void updatePreview() {
        Product product = selectedProduct();
        int quantity = readPositiveQuantity(false);
        double price = product == null ? 0.0 : product.getSalePrice();
        double total = quantity * price * (100 - discountBar.getProgress()) / 100.0;
        totalLabel.setText(getString(R.string.money_value, total));
    }

    /** Returns 0 while typing; completeSale performs the strict validation. */
    private int readPositiveQuantity(boolean showErrors) {
        String text = quantityInput.getText().toString().trim();
        try {
            int value = Integer.parseInt(text);
            if (value > 0) { return value; }
        } catch (NumberFormatException ignored) { }
        if (showErrors) { message(getString(R.string.error_positive_quantity)); }
        return 0;
    }

    private void completeSale() {
        Product product = selectedProduct();
        if (product == null) { message(getString(R.string.error_missing_product)); return; }
        if (quantityInput.getText().toString().trim().isEmpty()) {
            message(getString(R.string.error_required)); return;
        }
        int quantity = readPositiveQuantity(true);
        if (quantity <= 0) { return; }
        int discount = discountBar.getProgress();
        double total = quantity * product.getSalePrice() * (100 - discount) / 100.0;
        int selectedId = paymentGroup.getCheckedRadioButtonId();
        String method = getString(selectedId == R.id.rbCard ? R.string.payment_card
                : selectedId == R.id.rbCredit ? R.string.payment_credit : R.string.payment_cash);
        totalLabel.setText(getString(R.string.money_value, total));
        Map<String, String> params = new HashMap<>();
        params.put("product_name", product.getName());
        params.put("customer_name", selectedCustomer);
        params.put("quantity", String.valueOf(quantity));
        params.put("price", String.valueOf(product.getSalePrice()));
        params.put("discount", String.valueOf(discount));
        params.put("total", String.format(Locale.US, "%.2f", total));
        params.put("payment_method", method);
        final String productName = product.getName();
        final double unitPrice = product.getSalePrice();
        ApiClient.post(this, "sales.php", params, body -> {
            message(ApiClient.messageOf(this, body));
            if (ApiClient.isSuccess(body)) {
                showReceipt(productName, quantity, unitPrice, discount, method, total);
                quantityInput.setText("");
                totalLabel.setText(getString(R.string.money_value, total));
                loadProducts();  // Stock changed on the server.
            }
        });
    }

    /** Extra feature: a receipt pop-up after every successful sale (a dialog, not a new screen). */
    private void showReceipt(String productName, int quantity, double unitPrice,
                             int discount, String method, double total) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.receipt_title)
                .setMessage(getString(R.string.receipt_body, productName, selectedCustomer, quantity,
                        getString(R.string.money_value, unitPrice), discount, method,
                        getString(R.string.money_value, total)))
                .setPositiveButton(R.string.receipt_ok, null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CUSTOMER && resultCode == RESULT_OK && data != null) {
            String name = data.getStringExtra(CustomersActivity.EXTRA_CUSTOMER_NAME);
            if (name != null) {
                selectedCustomer = name;
                customerLabel.setText(name);
            }
        }
    }

    private void message(String text) { Toast.makeText(this, text, Toast.LENGTH_SHORT).show(); }
}
