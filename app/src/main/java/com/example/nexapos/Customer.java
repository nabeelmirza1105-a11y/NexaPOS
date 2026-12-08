package com.example.nexapos;

import org.json.JSONObject;

public class Customer {
    private final String name;
    private final String phone;
    private final String address;
    private final String type;

    public Customer(String name, String phone, String address, String type) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.type = type;
    }

    public static Customer fromJson(JSONObject o) {
        return new Customer(o.optString("name"), o.optString("phone"),
                o.optString("address"), o.optString("type"));
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getType() { return type; }

    @Override
    public String toString() { return name + "  •  " + phone; }
}
