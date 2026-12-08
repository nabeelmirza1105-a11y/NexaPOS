<?php
include "common.php";

$data = loadData();

if ($_SERVER["REQUEST_METHOD"] == "GET") {
    sendJson($data["customers"]);
}

$name = postValue("name");
$phone = postValue("phone");
$address = postValue("address");
$type = postValue("type");

if ($name == "" || $phone == "" || $address == "") {
    reply(false, "All fields are required");
}

$data["customers"][] = array(
    "id" => nextId($data["customers"]),
    "name" => $name,
    "phone" => $phone,
    "address" => $address,
    "type" => $type == "" ? "Retail" : $type
);
saveData($data);
reply(true, "Customer added: " . $name);
