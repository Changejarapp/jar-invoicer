#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
BASE_URL="${INVOICER_URL:-http://localhost:8081}"
OUT_DIR="$ROOT_DIR/test-output"

mkdir -p "$OUT_DIR"

# ---------------------------------------------------------------------------
# Wait for service
# ---------------------------------------------------------------------------
echo ">>> Waiting for jar-invoicer at $BASE_URL ..."
for i in $(seq 1 30); do
    if curl -sf "$BASE_URL/actuator/health" > /dev/null 2>&1; then
        echo ">>> Service is up"
        break
    fi
    if [ "$i" -eq 30 ]; then
        echo "ERROR: Service did not become healthy after 30 attempts. Is setup.sh running?"
        exit 1
    fi
    printf "    Attempt %d/30 — retrying in 2s...\n" "$i"
    sleep 2
done

# ---------------------------------------------------------------------------
# Helper
# ---------------------------------------------------------------------------
generate() {
    local name="$1"
    local endpoint="$2"
    local payload="$3"
    local out_file="$OUT_DIR/$name.pdf"

    printf ">>> %-30s" "Generating $name ..."
    http_code=$(curl -s -o "$out_file" -w "%{http_code}" \
        -X POST "$BASE_URL$endpoint" \
        -H "Content-Type: application/json" \
        -d "$payload")

    if [ "$http_code" = "200" ]; then
        size=$(wc -c < "$out_file" | tr -d ' ')
        echo "OK  (${size} bytes) → test-output/$name.pdf"
    else
        body=$(cat "$out_file")
        echo "FAILED (HTTP $http_code): $body"
        rm -f "$out_file"
        return 1
    fi
}

# ---------------------------------------------------------------------------
# Sale invoice
# ---------------------------------------------------------------------------
generate "sale-invoice" "/api/v1/invoice/sale/download" '{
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
}'

# ---------------------------------------------------------------------------
# Purchase invoice
# ---------------------------------------------------------------------------
generate "purchase-invoice" "/api/v1/invoice/purchase/download" '{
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
  "invoiceId": "PI-2025-001",
  "txnDate": "01/01/2025",
  "orderId": "ORD-2025-002",
  "items": [
    {
      "material": "gold",
      "materialDescription": "24K Gold Bar — 50g",
      "hsnCode": "7108",
      "quantity": "50.000",
      "quantityPrecision": "3",
      "rate": "6500.00",
      "totalAmount": "325000.00",
      "netTotal": "306603.77",
      "taxItems": [
        { "description": "CGST @1.5%", "amount": "2948.11" },
        { "description": "SGST @1.5%", "amount": "2948.11" }
      ]
    }
  ]
}'

# ---------------------------------------------------------------------------
# Delivery challan
# ---------------------------------------------------------------------------
generate "delivery-challan" "/api/v1/invoice/delivery/download" '{
  "companyName": "Acme Gold Pvt Ltd",
  "address": "42 Bullion Street",
  "city": "Mumbai",
  "state": "Maharashtra",
  "pinCode": "400001",
  "panNumber": "AAACG1234F",
  "gstNumber": "27AAACG1234F1Z5",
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
}'

# ---------------------------------------------------------------------------
# Credit note
# ---------------------------------------------------------------------------
generate "credit-note" "/api/v1/invoice/credit-note/download" '{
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
}'

# ---------------------------------------------------------------------------
echo ""
echo ">>> Done. PDFs saved to test-output/"
ls -lh "$OUT_DIR/"*.pdf 2>/dev/null || true
