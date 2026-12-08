# NexaPOS

A point of sale app for Android, built with Java and XML, backed by a PHP REST-style API with JSON file storage.

## Overview

NexaPOS manages products, customers, sales, purchases and reports. All data is stored on the server, so it remains available after the app is closed. Developed as Phase 3 of the Nexa POS project for Mobile Application Development.

## Features

| Module | Capabilities |
|---|---|
| Dashboard | Product and sale counters |
| Products | Add, delete (long press), live search |
| Customers | Add, select for a sale, call (long press) |
| Sales | Discount, payment method, stock check, receipt |
| Purchases | Restock, update purchase price, payment status |
| Reports | Sales, Purchase and Stock reports with totals |

## Tech Stack

- **App:** Java, XML, `HttpURLConnection`
- **Server:** PHP on Apache (XAMPP)
- **Storage:** `data.json`

## API

| Endpoint | GET | POST |
|---|---|---|
| `products.php` | All products | Add or delete a product |
| `customers.php` | All customers | Add a customer |
| `sales.php` | All sales | Record a sale |
| `purchases.php` | All purchases | Record a purchase |

## Getting Started

1. Copy the `nexapos` PHP folder into `C:\xampp\htdocs\` and start Apache. The PHP folder is submitted separately from this repository.
2. Open the project in Android Studio and let Gradle sync.
3. In `app/src/main/res/values/strings.xml`, set `api_base_url`:
   - Emulator: `http://10.0.2.2/nexapos/`
   - Physical device: `http://<your PC IP>/nexapos/` (same Wi-Fi network)
4. Click **Run**.

## Author

**Nabeel Mirza** (Registration No. 24108186)
SZABIST Islamabad

## License

Released under the [MIT License](LICENSE).
