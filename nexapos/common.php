<?php
// Shared helpers. Every API file includes this one.
define("DATA_FILE", __DIR__ . "/data.json");

function loadData() {
    $data = array();
    if (file_exists(DATA_FILE)) {
        $decoded = json_decode(file_get_contents(DATA_FILE), true);
        if (is_array($decoded)) { $data = $decoded; }
    }
    foreach (array("products", "customers", "sales", "purchases") as $key) {
        if (!isset($data[$key]) || !is_array($data[$key])) { $data[$key] = array(); }
    }
    return $data;
}

function saveData($data) {
    file_put_contents(DATA_FILE, json_encode($data, JSON_PRETTY_PRINT), LOCK_EX);
}

function sendJson($array) {
    header("Content-Type: application/json");
    echo json_encode($array);
    exit;
}

function reply($success, $message) {
    sendJson(array("success" => $success, "message" => $message));
}

function postValue($key) {
    return isset($_POST[$key]) ? trim($_POST[$key]) : "";
}

// Returns the index of the product with this name (case-insensitive), or -1.
function findProductIndex($products, $name) {
    foreach ($products as $i => $product) {
        if (strcasecmp($product["name"], trim($name)) == 0) { return $i; }
    }
    return -1;
}

function nextId($rows) {
    $max = 0;
    foreach ($rows as $row) {
        if (isset($row["id"]) && $row["id"] > $max) { $max = $row["id"]; }
    }
    return $max + 1;
}
