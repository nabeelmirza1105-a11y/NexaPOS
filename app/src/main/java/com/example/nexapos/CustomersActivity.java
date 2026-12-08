package com.example.nexapos;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CustomersActivity extends AppCompatActivity {
    public static final String EXTRA_SELECT_MODE = "nexa_select_mode";
    public static final String EXTRA_CUSTOMER_NAME = "nexa_customer_name";

    private EditText nameInput, phoneInput, addressInput;
    private RadioGroup typeGroup;
    private ArrayAdapter<Customer> adapter;
    private final ArrayList<Customer> customers = new ArrayList<>();
    private boolean selectMode;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_customers);
        UiInsets.apply(this);
        selectMode = getIntent().getBooleanExtra(EXTRA_SELECT_MODE, false);
        nameInput = findViewById(R.id.etCustomerName);
        phoneInput = findViewById(R.id.etPhone);
        addressInput = findViewById(R.id.etAddress);
        typeGroup = findViewById(R.id.rgCustomerType);
        ListView list = findViewById(R.id.listCustomers);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, customers);
        list.setAdapter(adapter);

        findViewById(R.id.btnAddCustomer).setOnClickListener(v -> addCustomer());
        findViewById(R.id.btnClear).setOnClickListener(v -> clearForm());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        list.setOnItemClickListener((parent, view, position, id) -> {
            Customer customer = customers.get(position);
            if (selectMode) {
                Intent result = new Intent();
                result.putExtra(EXTRA_CUSTOMER_NAME, customer.getName());
                setResult(RESULT_OK, result);
                finish();
            } else {
                message(getString(R.string.toast_customer_tapped, customer.getName()));
            }
        });
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            String phone = customers.get(position).getPhone().trim();
            if (phone.isEmpty()) {
                message(getString(R.string.error_missing_customer_phone));
                return true;
            }
            Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(phone)));
            try { startActivity(dial); }
            catch (ActivityNotFoundException exception) { message(getString(R.string.msg_no_dialer)); }
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCustomers();
    }

    /** GET customers.php and refresh the ListView. */
    private void loadCustomers() {
        ApiClient.get(this, "customers.php", body -> {
            try {
                JSONArray array = new JSONArray(body);
                customers.clear();
                for (int i = 0; i < array.length(); i++) {
                    customers.add(Customer.fromJson(array.getJSONObject(i)));
                }
                adapter.notifyDataSetChanged();
            } catch (Exception exception) {
                message(getString(R.string.error_bad_response));
            }
        });
    }

    private void addCustomer() {
        String name = nameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            message(getString(R.string.error_required));
            return;
        }
        String type = getString(typeGroup.getCheckedRadioButtonId() == R.id.rbWholesale
                ? R.string.type_wholesale : R.string.type_retail);
        Map<String, String> params = new HashMap<>();
        params.put("name", name);
        params.put("phone", phone);
        params.put("address", address);
        params.put("type", type);
        ApiClient.post(this, "customers.php", params, body -> {
            message(ApiClient.messageOf(this, body));
            if (ApiClient.isSuccess(body)) {
                clearForm();
                loadCustomers();
            }
        });
    }

    private void clearForm() {
        nameInput.setText("");
        phoneInput.setText("");
        addressInput.setText("");
        typeGroup.check(R.id.rbRetail);
    }

    private void message(String text) { Toast.makeText(this, text, Toast.LENGTH_SHORT).show(); }
}
