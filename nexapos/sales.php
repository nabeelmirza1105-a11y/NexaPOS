<?php
include "common.php";

$data = loadData();

if ($_SERVER["REQUEST_METHOD"] == "GET") {
    sendJson($data["sales"]);
}

$productName = postValue("product_name");
$customerName = postValue("customer_name");
$paymentMethod = postValue("payment_method");

if ($productName == "" || postValue("quantity") === "" || !is_numeric($_POST["quantity"])
    || !is_numeric(postValue("price")) || !is_numeric(postValue("total"))) {
    reply(false, "Invalid sale data");
}
$quantity = (int)$_POST["quantity"];
$discount = is_numeric(postValue("discount")) ? (int)$_POST["discount"] : 0;
if ($quantity <= 0) {
    reply(false, "Quantity must be greater than zero");
}

$index = findProductIndex($data["products"], $productName);
if ($index == -1) {
    reply(false, "Product does not exist");
}
if ($data["products"][$index]["quantity"] < $quantity) {
    reply(false, "Not enough stock. Available: " . $data["products"][$index]["quantity"]);
}

$data["products"][$index]["quantity"] -= $quantity;
$data["sales"][] = array(
    "id" => nextId($data["sales"]),
    "product_name" => $data["products"][$index]["name"],
    "customer_name" => $customerName,
    "quantity" => $quantity,
    "price" => (float)$_POST["price"],
    "discount" => $discount,
    "total" => (float)$_POST["total"],
    "payment_method" => $paymentMethod,
    "date_time" => date("Y-m-d H:i:s")
);
saveData($data);
reply(true, "Sale recorded. Stock updated.");
