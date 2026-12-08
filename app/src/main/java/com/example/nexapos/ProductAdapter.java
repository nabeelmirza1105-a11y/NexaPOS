package com.example.nexapos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.List;

/** Uses a custom row layout so low stock is visible in red. */
public class ProductAdapter extends ArrayAdapter<Product> {

    public ProductAdapter(@NonNull Context context, @NonNull List<Product> products) {
        super(context, 0, products);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = LayoutInflater.from(getContext()).inflate(R.layout.row_product, parent, false);
        }
        Product product = getItem(position);
        TextView name = row.findViewById(R.id.tvRowName);
        TextView categoryPrice = row.findViewById(R.id.tvRowCategoryPrice);
        TextView quantity = row.findViewById(R.id.tvRowQty);
        if (product != null) {
            name.setText(product.getName());
            categoryPrice.setText(getContext().getString(R.string.row_price,
                    product.getCategory(), getContext().getString(R.string.money_value, product.getSalePrice())));
            if (product.getQuantity() < 5) {
                quantity.setText(getContext().getString(R.string.row_low_stock, product.getQuantity()));
                quantity.setTextColor(ContextCompat.getColor(getContext(), R.color.nexa_warning));
                quantity.setBackgroundResource(R.drawable.bg_stock_low);
            } else {
                quantity.setText(getContext().getString(R.string.row_stock, product.getQuantity()));
                quantity.setTextColor(ContextCompat.getColor(getContext(), R.color.nexa_accent));
                quantity.setBackgroundResource(R.drawable.bg_alert);
            }
        }
        return row;
    }
}
