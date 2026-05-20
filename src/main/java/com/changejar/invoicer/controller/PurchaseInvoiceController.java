package com.changejar.invoicer.controller;

import com.changejar.invoicer.model.request.PurchaseInvoiceRequest;
import com.changejar.invoicer.model.response.InvoiceResponse;
import com.changejar.invoicer.service.PurchaseInvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/invoice/purchase")
public class PurchaseInvoiceController {

    private final PurchaseInvoiceService purchaseInvoiceService;

    public PurchaseInvoiceController(PurchaseInvoiceService purchaseInvoiceService) {
        this.purchaseInvoiceService = purchaseInvoiceService;
    }

    @PostMapping
    public ResponseEntity<InvoiceResponse> generate(@Valid @RequestBody PurchaseInvoiceRequest request) {
        String url = purchaseInvoiceService.generate(request);
        return ResponseEntity.ok(InvoiceResponse.builder().url(url).build());
    }

    @PostMapping("/download")
    public ResponseEntity<byte[]> download(@Valid @RequestBody PurchaseInvoiceRequest request) {
        byte[] pdf = purchaseInvoiceService.generateBytes(request);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"purchase-invoice.pdf\"")
                .body(pdf);
    }
}
