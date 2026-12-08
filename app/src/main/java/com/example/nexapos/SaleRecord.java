package com.example.nexapos;

import org.json.JSONObject;

import java.util.Locale;

public class SaleRecord {
    private final String productName;
    private final String customerName;
    private final int quantity;
    private final double price;
    private final int discount;
    private final double total;
    private final String paymentMethod;
    private final String dateTime;

    public SaleRecord(String productName, String customerName, int quantity,
                      double price, int discount, double total, String paymentMethod,
                      String dateTime) {
        this.productName = productName;
        this.customerName = customerName;
        this.quantity = quantity;
        this.price = price;
        this.discount = discount;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.dateTime = dateTime;
    }

    public static SaleRecord fromJson(JSONObject o) {
        return new SaleRecord(o.optString("product_name"), o.optString("customer_name"),
                o.optInt("quantity"), o.optDouble("price", 0), o.optInt("discount"),
                o.optDouble("total", 0), o.optString("payment_method"), o.optString("date_time"));
    }

    public String getProductName() { return productName; }
    public String getCustomerName() { return customerName; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public int getDiscount() { return discount; }
    public double getTotal() { return total; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getDateTime() { return dateTime; }

    @Override
    public String toString() {
        return String.format(Locale.getDefault(),
                "%s  •  %s  |  %s  |  Qty %d  |  %d%% off  |  Rs %,.2f  |  %s",
                dateTime, paymentMethod, productName, quantity, discount, total, customerName);
    }
}
