# jar-invoicer

A Spring Boot microservice that owns invoice HTML templates and populates them with business data. Delegates PDF rendering to [jar-invoice-generator](../jar-invoice-generator) and stores the result in S3, returning a CDN URL.

---

## Architecture

```
caller (e.g. jar-digigold)
    │
    │  POST /api/v1/invoice/{type}  (JSON with typed invoice data)
    ▼
jar-invoicer
    │  1. Populates HTML template with request data
    │  2. POST /api/v1/pdf  →  jar-invoice-generator  (returns PDF bytes)
    │  3. Uploads PDF to S3
    │
    └──► returns { "url": "https://cdn.myjar.app/..." }
```

**jar-invoice-generator** must be running and reachable — it handles the actual HTML → PDF conversion using [iText pdfHTML](https://itextpdf.com/products/itext-core).

---

## Requirements

| Tool   | Version |
|--------|---------|
| Java   | 21+     |
| Gradle | 8.x     |
| Docker | 24+     |

---

## Quick Start

### Run locally

```bash
PDF_SERVICE_URL=http://localhost:8080 \
AWS_S3_BUCKET=changejar \
AWS_REGION=ap-south-1 \
ENV_IDENTIFIER=dev \
./gradlew bootRun
```

The service starts on `http://localhost:8081`.

### Run with Docker Compose

```bash
docker compose up --build
```

To run in the background:

```bash
docker compose up --build -d
```

To stop:

```bash
docker compose down
```

---

## Configuration

All settings are in `src/main/resources/application.yml`. Override via environment variables:

| Environment Variable   | Default                   | Description                                                         |
|------------------------|---------------------------|---------------------------------------------------------------------|
| `PDF_SERVICE_URL`      | `http://localhost:8080`   | Base URL of the jar-invoice-generator service                       |
| `ENV_IDENTIFIER`       | `prod`                    | Environment segment in the S3 path (`prod`, `staging`, `dev`)      |
| `AWS_S3_BUCKET`        | `changejar`               | S3 bucket name                                                      |
| `AWS_REGION`           | `ap-south-1`              | AWS region                                                          |
| `AWS_ACCESS_KEY_ID`    | —                         | AWS credentials (or use IAM role)                                   |
| `AWS_SECRET_ACCESS_KEY`| —                         | AWS credentials (or use IAM role)                                   |

### S3 URL format

Generated PDFs are stored under:

```
digigold/transaction_invoices/{ENV_IDENTIFIER}/{invoice-type}/{fileName}.pdf
```

And served via CDN as:

```
https://cdn.myjar.app/digigold/transaction_invoices/{ENV_IDENTIFIER}/{invoice-type}/{fileName}.pdf
```

**Delivery invoices** include the tenant ID as an extra subfolder:

```
https://cdn.myjar.app/digigold/transaction_invoices/{ENV_IDENTIFIER}/delivery-invoices/{tenantId}/{fileName}.pdf
```

---

## API Reference

### Base URL

```
http://localhost:8081
```

All endpoints accept `application/json` and return `application/json`.

---

### `POST /api/v1/invoice/sale`

Generate a sale invoice PDF.

**Request body**

```json
{
  "companyName": "Acme Gold",
  "address": "123 Main St",
  "city": "Mumbai",
  "state": "Maharashtra",
  "pinCode": "400001",
  "panNumber": "ABCDE1234F",
  "gstNumber": "27ABCDE1234F1Z5",
  "cinNumber": "U12345MH2020PTC123456",
  "userId": "USR001",
  "userName": "Ravi Kumar",
  "phoneNumber": "9876543210",
  "nameVisibility": "visible",
  "phoneVisibility": "visible",
  "invoiceId": "INV-001",
  "txnDate": "04/08/2024",
  "orderId": "ORD-001",
  "items": [
    {
      "material": "gold",
      "materialDescription": "24K Gold",
      "hsnCode": "7108",
      "quantity": "10.000",
      "quantityPrecision": "3",
      "rate": "5000.00",
      "totalAmount": "50000.00",
      "netTotal": "47169.81",
      "taxDescription": "CGST @1.5% + SGST @1.5%",
      "taxAmount": "1416.00",
      "taxItems": [
        { "description": "CGST @1.5%", "amount": "708.00" },
        { "description": "SGST @1.5%", "amount": "708.00" }
      ]
    }
  ]
}
```

Each entry in `items` produces one page in the PDF.

**Response**

```json
{ "url": "https://cdn.myjar.app/digigold/transaction_invoices/prod/sale-invoices/17a5f79045c34e3f80fba2a9b3aab536.pdf" }
```

---

### `POST /api/v1/invoice/purchase`

Generate a purchase invoice PDF. Same shape as the sale invoice request but without `taxDescription` / `taxAmount` top-level fields on items.

---

### `POST /api/v1/invoice/delivery`

Generate a delivery challan PDF.

**Request body (key fields)**

```json
{
  "companyName": "Acme Gold",
  "address": "123 Main St",
  "city": "Mumbai",
  "state": "Maharashtra",
  "pinCode": "400001",
  "userId": "USR001",
  "tenantId": "65cb8d83eee15d1b31e7c8bb",
  "challanId": "DCH-001",
  "txnDate": "04/08/2024",
  "billingUserName": "Ravi Kumar",
  "billingAddress": "456 Buyer Lane",
  "billingCity": "Pune",
  "billingState": "Maharashtra",
  "billingPinCode": "411001",
  "billingPhone": "9876543210",
  "shippingUserName": "Ravi Kumar",
  "shippingAddress": "456 Buyer Lane",
  "shippingCity": "Pune",
  "shippingState": "Maharashtra",
  "shippingPinCode": "411001",
  "shippingPhone": "9876543210",
  "items": [
    {
      "materialName": "24K Gold",
      "hsnCode": "7108",
      "quantity": "10.000",
      "weight": "10.000g",
      "rate": "5000.00",
      "totalAmount": "50000.00",
      "netTotal": "47169.81"
    }
  ]
}
```

**Response**

```json
{ "url": "https://cdn.myjar.app/digigold/transaction_invoices/prod/delivery-invoices/65cb8d83eee15d1b31e7c8bb/17a5f79045c34e3f80fba2a9b3aab536.pdf" }
```

---

### `POST /api/v1/invoice/credit-note`

Generate a credit note PDF. Credit notes are stored in the `purchase-invoices/` folder, matching the behaviour in jar-digigold.

**Request body (key fields)**

```json
{
  "companyName": "Acme Gold",
  "address": "123 Main St",
  "city": "Mumbai",
  "state": "Maharashtra",
  "pinCode": "400001",
  "userId": "USR001",
  "creditNoteId": "CN-001",
  "creditNoteDate": "04/08/2024",
  "txnDate": "04/08/2024",
  "orderId": "ORD-001",
  "items": [
    {
      "materialDescription": "24K Gold",
      "hsnCode": "7108",
      "quantity": "2.000",
      "quantityPrecision": "3",
      "rate": "5000.00",
      "totalAmount": "10000.00",
      "netTotal": "9433.96"
    }
  ]
}
```

---

### `GET /actuator/health`

```bash
curl http://localhost:8081/actuator/health
```

```json
{ "status": "UP" }
```

---

### Error Response Format

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "companyName": "must not be blank",
    "items": "must not be empty"
  },
  "timestamp": "2024-08-04T00:00:00Z"
}
```

---

## Project Structure

```
jar-invoicer/
├── src/
│   ├── main/
│   │   ├── java/com/changejar/invoicer/
│   │   │   ├── InvoicerApplication.java
│   │   │   ├── config/
│   │   │   │   ├── RestClientConfig.java       # HTTP client for jar-invoice-generator
│   │   │   │   └── S3Config.java               # AWS S3 client
│   │   │   ├── controller/
│   │   │   │   ├── SaleInvoiceController.java
│   │   │   │   ├── PurchaseInvoiceController.java
│   │   │   │   ├── DeliveryInvoiceController.java
│   │   │   │   └── CreditNoteController.java
│   │   │   ├── service/
│   │   │   │   ├── TemplateService.java         # Loads HTML templates at startup
│   │   │   │   ├── SaleInvoiceService.java
│   │   │   │   ├── PurchaseInvoiceService.java
│   │   │   │   ├── DeliveryInvoiceService.java
│   │   │   │   ├── CreditNoteService.java
│   │   │   │   ├── PdfClientService.java        # Calls jar-invoice-generator
│   │   │   │   └── S3Service.java               # Uploads to S3, returns CDN URL
│   │   │   ├── model/
│   │   │   │   ├── request/                     # Typed DTOs per invoice type
│   │   │   │   └── response/                    # InvoiceResponse, ErrorResponse
│   │   │   └── exception/
│   │   │       ├── InvoiceGenerationException.java
│   │   │       └── GlobalExceptionHandler.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── invoice_format/
│   │           ├── sale_invoice.html
│   │           ├── purchase_invoice.html
│   │           ├── delivery_invoice.html
│   │           └── credit_note.html
│   └── test/
│       └── java/com/changejar/invoicer/
├── Dockerfile
├── docker-compose.yml
├── build.gradle
├── settings.gradle
└── README.md
```

---

## How It Works

1. At startup, `TemplateService` reads all four HTML templates from the classpath and holds them in memory.
2. When a request arrives, the relevant invoice service maps the typed DTO fields to `#placeholder#` keys and calls `TemplateService.populateTemplate()`, which performs string replacement.
3. Each item in the request produces one populated HTML string (one page).
4. `PdfClientService` sends the list of HTML pages to jar-invoice-generator (`POST /api/v1/pdf`) and receives PDF bytes.
5. `S3Service` uploads the bytes to S3 at `digigold/transaction_invoices/{env}/{type}/...` and returns the `https://cdn.myjar.app/...` URL.

---

## License

This service is part of a system that uses [iText pdfHTML](https://itextpdf.com/products/itext-core) (via jar-invoice-generator) for PDF rendering. iText is licensed under [AGPL v3](https://www.gnu.org/licenses/agpl-3.0.html).

In keeping with AGPL requirements, this project is also licensed under **AGPL v3**. If you deploy or distribute this software — including over a network — you must make the complete corresponding source code available under the same license.

For use in proprietary or closed-source products, a [commercial iText licence](https://itextpdf.com/sales) is required.
