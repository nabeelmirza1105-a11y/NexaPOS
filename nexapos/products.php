<?php
include "common.php";

$data = loadData();

if ($_SERVER["REQUEST_METHOD"] == "GET") {
    sendJson($data["products"]);
}

$action = postValue("action");

if ($action == "add") {
    $name = postValue("name");
    $category = postValue("category");
    if ($name == "" || $category == "" || postValue("sale_price") === ""
        || postValue("purchase_price") === "" || postValue("quantity") === "") {
        reply(false, "All fields are required");
    }
    if (!is_numeric($_POST["sale_price"]) || !is_numeric($_POST["purchase_price"])
        || !is_numeric($_POST["quantity"])
        || $_POST["sale_price"] < 0 || $_POST["purchase_price"] < 0 || $_POST["quantity"] < 0) {
        reply(false, "Invalid number");
    }
    if (findProductIndex($data["products"], $name) != -1) {
        reply(false, "Product already exists");
    }
    $data["products"][] = array(
        "id" => nextId($data["products"]),
        "name" => $name,
        "category" => $category,
        "sale_price" => (float)$_POST["sale_price"],
        "purchase_price" => (float)$_POST["purchase_price"],
        "quantity" => (int)$_POST["quantity"],
        "taxable" => filter_var(postValue("taxable"), FILTER_VALIDATE_BOOLEAN)
    );
    saveData($data);
    reply(true, "Product added: " . $name);
}

if ($action == "delete") {
    $id = (int)postValue("id");
    foreach ($data["products"] as $i => $product) {
        if ($product["id"] == $id) {
            $removed = $product["name"];
            array_splice($data["products"], $i, 1);
            saveData($data);
            reply(true, "Removed: " . $removed);
        }
    }
    reply(false, "Product not found");
}

reply(false, "Unknown action");
