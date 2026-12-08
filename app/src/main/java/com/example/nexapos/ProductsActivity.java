package com.example.nexapos;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ProductsActivity extends AppCompatActivity {
    private EditText nameInput, salePriceInput, purchasePriceInput, quantityInput;
    private Spinner categorySpinner;
    private CheckBox taxableCheck;
    private ProductAdapter adapter;
    private final ArrayList<Product> products = new ArrayList<>();  // everything from the server
    private final ArrayList<Product> shown = new ArrayList<>();     // what the search box lets through
    private EditText searchInput;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_products);
        UiInsets.apply(this);
        nameInput = findViewById(R.id.etProductName);
        salePriceInput = findViewById(R.id.etSalePrice);
        purchasePriceInput = findViewById(R.id.etPurchasePrice);
        quantityInput = findViewById(R.id.etQuantity);
        categorySpinner = findViewById(R.id.spCategory);
        taxableCheck = findViewById(R.id.cbTaxable);
        ListView list = findViewById(R.id.listProducts);
        adapter = new ProductAdapter(this, shown);
        searchInput = findViewById(R.id.etSearch);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { applyFilter(); }
            @Override public void afterTextChanged(Editable s) { }
        });
        list.setAdapter(adapter);

        findViewById(R.id.btnAddProduct).setOnClickListener(v -> addProduct());
        findViewById(R.id.btnClear).setOnClickListener(v -> clearForm());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            deleteProduct(shown.get(position));
            return true;  // Consume the long-press event.
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    /** GET products.php and refresh the ListView. */
    private void loadProducts() {
        ApiClient.get(this, "products.php", body -> {
            try {
                JSONArray array = new JSONArray(body);
                products.clear();
                for (int i = 0; i < array.length(); i++) {
                    products.add(Product.fromJson(array.getJSONObject(i)));
                }
                applyFilter();
            } catch (Exception exception) {
                message(getString(R.string.error_bad_response));
            }
        });
    }

    /** Extra feature: live search by name or category (client side). */
    private void applyFilter() {
        String query = searchInput.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
        shown.clear();
        for (Product product : products) {
            if (query.isEmpty() || product.getName().toLowerCase(java.util.Locale.ROOT).contains(query)
                    || product.getCategory().toLowerCase(java.util.Locale.ROOT).contains(query)) {
                shown.add(product);
            }
        }
        adapter.notifyDataSetChanged();
    }

    /** POST products.php (action = delete). */
    private void deleteProduct(Product product) {
        Map<String, String> params = new HashMap<>();
        params.put("action", "delete");
        params.put("id", String.valueOf(product.getId()));
        ApiClient.post(this, "products.php", params, body -> {
            message(ApiClient.messageOf(this, body));
            if (ApiClient.isSuccess(body)) { loadProducts(); }
        });
    }

    private void addProduct() {
        String name = nameInput.getText().toString().trim();
        String saleText = salePriceInput.getText().toString().trim();
        String purchaseText = purchasePriceInput.getText().toString().trim();
        String qtyText = quantityInput.getText().toString().trim();
        if (name.isEmpty() || saleText.isEmpty() || purchaseText.isEmpty() || qtyText.isEmpty()) {
            message(getString(R.string.error_required));
            return;
        }
        try {
            double salePrice = Double.parseDouble(saleText);
            double purchasePrice = Double.parseDouble(purchaseText);
            int quantity = Integer.parseInt(qtyText);
            if (!Double.isFinite(salePrice) || !Double.isFinite(purchasePrice)
                    || salePrice < 0 || purchasePrice < 0 || quantity < 0) {
                message(getString(R.string.error_invalid_number));
                return;
            }
            Map<String, String> params = new HashMap<>();
            params.put("action", "add");
            params.put("name", name);
            params.put("category", categorySpinner.getSelectedItem().toString());
            params.put("sale_price", String.valueOf(salePrice));
            params.put("purchase_price", String.valueOf(purchasePrice));
            params.put("quantity", String.valueOf(quantity));
            params.put("taxable", String.valueOf(taxableCheck.isChecked()));
            ApiClient.post(this, "products.php", params, body -> {
                message(ApiClient.messageOf(this, body));
                if (ApiClient.isSuccess(body)) {
                    clearForm();
                    loadProducts();
                }
            });
        } catch (NumberFormatException exception) {
            message(getString(R.string.error_invalid_number));
        }
    }

    private void clearForm() {
        nameInput.setText("");
        salePriceInput.setText("");
        purchasePriceInput.setText("");
        quantityInput.setText("");
        categorySpinner.setSelection(0);
        taxableCheck.setChecked(false);
    }

    private void message(String text) { Toast.makeText(this, text, Toast.LENGTH_SHORT).show(); }
}
