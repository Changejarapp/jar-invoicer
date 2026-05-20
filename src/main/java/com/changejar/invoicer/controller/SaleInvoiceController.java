package com.changejar.invoicer.controller;

import com.changejar.invoicer.model.request.SaleInvoiceRequest;
import com.changejar.invoicer.model.response.InvoiceResponse;
import com.changejar.invoicer.service.SaleInvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/invoice/sale")
public class SaleInvoiceController {

    private final SaleInvoiceService saleInvoiceService;

    public SaleInvoiceController(SaleInvoiceService saleInvoiceService) {
        this.saleInvoiceService = saleInvoiceService;
    }

    @PostMapping
    public ResponseEntity<InvoiceResponse> generate(@Valid @RequestBody SaleInvoiceRequest request) {
        String url = saleInvoiceService.generate(request);
        return ResponseEntity.ok(InvoiceResponse.builder().url(url).build());
    }

    @PostMapping("/download")
    public ResponseEntity<byte[]> download(@Valid @RequestBody SaleInvoiceRequest request) {
        byte[] pdf = saleInvoiceService.generateBytes(request);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"sale-invoice.pdf\"")
                .body(pdf);
    }
}
