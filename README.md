# jar-invoicer

A Spring Boot microservice that owns invoice HTML templates and populates them with business data. Delegates PDF rendering to [jar-pdf-generator](https://github.com/Changejarapp/jar-pdf-generator) and stores the result in S3, returning a CDN URL.

---

## Architecture

```
caller
    │
    │  POST /api/v1/invoice/{type}  (JSON with invoice data)
    ▼
jar-invoicer
    │  1. Populates HTML template with request data
    │  2. POST /api/v1/pdf  →  jar-pdf-generator  (returns PDF bytes)
    │  3. Uploads PDF to S3          ← skipped on /download endpoints
    │
    └──► returns { "url": "https://cdn.myjar.app/..." }
         or  application/pdf bytes (download endpoints)
```

---

## Requirements

| Tool   | Version |
|--------|---------|
| Java   | 21+     |
| Gradle | 8.x     |
| Docker | 24+     |

---

## Quick Start

### 1. Start both services

```bash
./scripts/setup.sh          # foreground — logs to terminal
./scripts/setup.sh -d       # background — detached
```

On first run, the script clones [jar-pdf-generator](https://github.com/Changejarapp/jar-pdf-generator) into `vendor/` and builds both Docker images. Subsequent runs skip the clone and reuse cached layers.

jar-invoicer starts on `http://localhost:8081`. jar-pdf-generator runs internally on port 8080 (not exposed to the host).

### 2. Generate test PDFs

```bash
./scripts/generate-test-pdfs.sh
```

Waits for the service to be healthy, then hits all four `/download` endpoints with realistic sample data and saves the results to `test-output/`.

### Stop

```bash
docker compose down
```

---

## Configuration

All settings are in `src/main/resources/application.yml`. Override via environment variables:

| Environment Variable    | Default                 | Description                                                    |
|-------------------------|-------------------------|----------------------------------------------------------------|
| `PDF_SERVICE_URL`       | `http://localhost:8080` | Base URL of jar-pdf-generator                                  |
| `ENV_IDENTIFIER`        | `prod`                  | Environment segment in the S3 path (`prod`, `staging`, `dev`) |
| `AWS_S3_BUCKET`         | `changejar`             | S3 bucket name                                                 |
| `AWS_REGION`            | `ap-south-1`            | AWS region                                                     |
| `AWS_ACCESS_KEY_ID`     | —                       | AWS credentials (or use an IAM role)                           |
| `AWS_SECRET_ACCESS_KEY` | —                       | AWS credentials (or use an IAM role)                           |

AWS credentials are only needed for the S3 upload endpoints. The `/download` endpoints work without them.

### Run locally without Docker

```bash
PDF_SERVICE_URL=http://localhost:8080 \
AWS_S3_BUCKET=changejar \
AWS_REGION=ap-south-1 \
./gradlew bootRun
```

---

## API Reference

### Base URL

```
http://localhost:8081
```

All endpoints accept `application/json`.

---

### Sale invoice

| Method | Path | Returns |
|--------|------|---------|
| `POST` | `/api/v1/invoice/sale` | `{ "url": "..." }` — uploads to S3 |
| `POST` | `/api/v1/invoice/sale/download` | `application/pdf` — returned directly |

**Request body**

```json
{
  "companyName": "Acme Gold Pvt Ltd",
  "address": "42 Bullion Street",
  "city": "Mumbai",
  "state": "Maharashtra",
  "pinCode": "400001",
  "panNumber": "AAACG1234F",
  "gstNumber": "27AAACG1234F1Z5",
  "cinNumber": "U74999MH2020PTC123456",
  "userId": "USR-001",
  "userName": "Ravi Kumar",
  "phoneNumber": "9876543210",
  "nameVisibility": "visible",
  "phoneVisibility": "visible",
  "invoiceId": "SI-2025-001",
  "txnDate": "01/01/2025",
  "orderId": "ORD-2025-001",
  "items": [
    {
      "material": "gold",
      "materialDescription": "24K Gold Coin — 10g",
      "hsnCode": "7108",
      "quantity": "10.000",
      "quantityPrecision": "3",
      "rate": "6500.00",
      "totalAmount": "65000.00",
      "netTotal": "61320.76",
      "taxDescription": "CGST @1.5% + SGST @1.5%",
      "taxAmount": "1179.24",
      "taxItems": [
        { "description": "CGST @1.5%", "amount": "589.62" },
        { "description": "SGST @1.5%", "amount": "589.62" }
      ]
    }
  ]
}
```

Each entry in `items` produces one page in the PDF.

---

### Purchase invoice

| Method | Path | Returns |
|--------|------|---------|
| `POST` | `/api/v1/invoice/purchase` | `{ "url": "..." }` |
| `POST` | `/api/v1/invoice/purchase/download` | `application/pdf` |

Same shape as the sale invoice request. Items do not have `taxDescription` / `taxAmount` at the top level.

---

### Delivery challan

| Method | Path | Returns |
|--------|------|---------|
| `POST` | `/api/v1/invoice/delivery` | `{ "url": "..." }` |
| `POST` | `/api/v1/invoice/delivery/download` | `application/pdf` |

**Request body (key fields)**

```json
{
  "companyName": "Acme Gold Pvt Ltd",
  "address": "42 Bullion Street",
  "city": "Mumbai",
  "state": "Maharashtra",
  "pinCode": "400001",
  "userId": "USR-001",
  "tenantId": "tenant-001",
  "challanId": "DC-2025-001",
  "txnDate": "01/01/2025",
  "billingUserName": "Ravi Kumar",
  "billingAddress": "12 Receiver Lane",
  "billingCity": "Pune",
  "billingState": "Maharashtra",
  "billingPinCode": "411001",
  "billingPhone": "9876543210",
  "shippingUserName": "Ravi Kumar",
  "shippingAddress": "12 Receiver Lane",
  "shippingCity": "Pune",
  "shippingState": "Maharashtra",
  "shippingPinCode": "411001",
  "shippingPhone": "9876543210",
  "items": [
    {
      "materialName": "24K Gold Coin",
      "hsnCode": "7108",
      "quantity": "5.000",
      "weight": "5.000g",
      "rate": "6500.00",
      "totalAmount": "32500.00",
      "netTotal": "30660.38"
    }
  ]
}
```

---

### Credit note

| Method | Path | Returns |
|--------|------|---------|
| `POST` | `/api/v1/invoice/credit-note` | `{ "url": "..." }` |
| `POST` | `/api/v1/invoice/credit-note/download` | `application/pdf` |

**Request body (key fields)**

```json
{
  "companyName": "Acme Gold Pvt Ltd",
  "address": "42 Bullion Street",
  "city": "Mumbai",
  "state": "Maharashtra",
  "pinCode": "400001",
  "userId": "USR-001",
  "creditNoteId": "CN-2025-001",
  "creditNoteDate": "01/01/2025",
  "txnDate": "01/01/2025",
  "orderId": "ORD-2025-001",
  "items": [
    {
      "materialDescription": "24K Gold Coin — 10g (returned)",
      "hsnCode": "7108",
      "quantity": "2.000",
      "quantityPrecision": "3",
      "rate": "6500.00",
      "totalAmount": "13000.00",
      "netTotal": "12264.15",
      "taxItems": [
        { "description": "CGST @1.5%", "amount": "117.92" },
        { "description": "SGST @1.5%", "amount": "117.92" }
      ]
    }
  ]
}
```

---

### Health check

```bash
curl http://localhost:8081/actuator/health
```

```json
{ "status": "UP" }
```

---

### Error response format

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "companyName": "must not be blank",
    "items": "must not be empty"
  },
  "timestamp": "2025-01-01T00:00:00Z"
}
```

---

## Project Structure

```
jar-invoicer/
├── scripts/
│   ├── setup.sh                  # Clone generator, build images, start stack
│   └── generate-test-pdfs.sh     # Hit all /download endpoints, save to test-output/
├── src/
│   └── main/
│       ├── java/com/changejar/invoicer/
│       │   ├── controller/       # One controller per invoice type
│       │   ├── service/          # Template population, PDF client, S3 upload
│       │   ├── model/            # Typed request/response DTOs
│       │   ├── config/           # RestClient and S3 beans
│       │   └── exception/        # Global exception handler
│       └── resources/
│           ├── application.yml
│           └── invoice_format/   # HTML templates (sale, purchase, delivery, credit note)
├── Dockerfile
├── docker-compose.yml            # Boots jar-invoicer + jar-pdf-generator together
├── build.gradle
└── README.md
```

---

## How It Works

1. At startup, `TemplateService` reads all four HTML templates from the classpath into memory.
2. When a request arrives, the relevant service maps the typed DTO fields to `#placeholder#` keys and calls `TemplateService.populateTemplate()`.
3. Each item in the request produces one populated HTML string (one page).
4. `PdfClientService` sends the list of pages to jar-pdf-generator (`POST /api/v1/pdf`) and receives PDF bytes.
5. **S3 path** — `S3Service` uploads the bytes and returns a `https://cdn.myjar.app/...` URL.
   **Download path** — the bytes are returned directly as `application/pdf`.

---

## License

This project uses [iText pdfHTML](https://itextpdf.com/products/itext-core) (via jar-pdf-generator), which is licensed under [AGPL v3](https://www.gnu.org/licenses/agpl-3.0.html). In keeping with AGPL requirements, this project is also licensed under **AGPL v3** — see [LICENSE](LICENSE).

If you deploy or distribute this software (including over a network) you must make the complete corresponding source code available under the same license.

For use in proprietary or closed-source products, a [commercial iText licence](https://itextpdf.com/sales) is required.
