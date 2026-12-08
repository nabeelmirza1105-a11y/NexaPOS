package com.example.nexapos;

import org.json.JSONObject;

import java.util.Locale;

public class PurchaseRecord {
    private final String productName;
    private final int quantity;
    private final double price;
    private final double total;
    private final String paymentStatus;
    private final String dateTime;

    public PurchaseRecord(String productName, int quantity, double price,
                          double total, String paymentStatus, String dateTime) {
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.total = total;
        this.paymentStatus = paymentStatus;
        this.dateTime = dateTime;
    }

    public static PurchaseRecord fromJson(JSONObject o) {
        return new PurchaseRecord(o.optString("product_name"), o.optInt("quantity"),
                o.optDouble("price", 0), o.optDouble("total", 0),
                o.optString("payment_status"), o.optString("date_time"));
    }

    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public double getTotal() { return total; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getDateTime() { return dateTime; }

    @Override
    public String toString() {
        return String.format(Locale.getDefault(),
                "%s  •  %s  |  %s  |  Qty %d  |  Rs %,.2f",
                dateTime, paymentStatus, productName, quantity, total);
    }
}
