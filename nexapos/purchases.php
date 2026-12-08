<?php
include "common.php";

$data = loadData();

if ($_SERVER["REQUEST_METHOD"] == "GET") {
    sendJson($data["purchases"]);
}

$productName = postValue("product_name");
$paymentStatus = postValue("payment_status");

if ($productName == "" || !is_numeric(postValue("quantity"))
    || !is_numeric(postValue("price")) || !is_numeric(postValue("total"))) {
    reply(false, "Invalid purchase data");
}
$quantity = (int)$_POST["quantity"];
if ($quantity <= 0) {
    reply(false, "Quantity must be greater than zero");
}

$index = findProductIndex($data["products"], $productName);
if ($index == -1) {
    reply(false, "Product does not exist");
}

$data["products"][$index]["quantity"] += $quantity;
$data["products"][$index]["purchase_price"] = (float)$_POST["price"];
$data["purchases"][] = array(
    "id" => nextId($data["purchases"]),
    "product_name" => $data["products"][$index]["name"],
    "quantity" => $quantity,
    "price" => (float)$_POST["price"],
    "total" => (float)$_POST["total"],
    "payment_status" => $paymentStatus,
    "date_time" => date("Y-m-d H:i:s")
);
saveData($data);
reply(true, "Purchase recorded. Stock updated.");
