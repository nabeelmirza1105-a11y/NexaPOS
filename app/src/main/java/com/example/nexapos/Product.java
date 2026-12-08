package com.example.nexapos;

/** A product and its current inventory. Created from the JSON sent by products.php. */
import org.json.JSONObject;

public class Product {
    private final int id;
    private final String name;
    private final String category;
    private final double salePrice;
    private double purchasePrice;
    private int quantity;
    private final boolean taxable;

    public Product(int id, String name, String category, double salePrice,
                   double purchasePrice, int quantity, boolean taxable) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.salePrice = salePrice;
        this.purchasePrice = purchasePrice;
        this.quantity = quantity;
        this.taxable = taxable;
    }

    public static Product fromJson(JSONObject o) {
        return new Product(o.optInt("id"), o.optString("name"), o.optString("category"),
                o.optDouble("sale_price", 0), o.optDouble("purchase_price", 0),
                o.optInt("quantity", 0), o.optBoolean("taxable", false));
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getSalePrice() { return salePrice; }
    public double getPurchasePrice() { return purchasePrice; }
    public int getQuantity() { return quantity; }
    public boolean isTaxable() { return taxable; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
