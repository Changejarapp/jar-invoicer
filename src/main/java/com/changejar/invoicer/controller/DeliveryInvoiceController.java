package com.changejar.invoicer.controller;

import com.changejar.invoicer.model.request.DeliveryInvoiceRequest;
import com.changejar.invoicer.model.response.InvoiceResponse;
import com.changejar.invoicer.service.DeliveryInvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/invoice/delivery")
public class DeliveryInvoiceController {

    private final DeliveryInvoiceService deliveryInvoiceService;

    public DeliveryInvoiceController(DeliveryInvoiceService deliveryInvoiceService) {
        this.deliveryInvoiceService = deliveryInvoiceService;
    }

    @PostMapping
    public ResponseEntity<InvoiceResponse> generate(@Valid @RequestBody DeliveryInvoiceRequest request) {
        String url = deliveryInvoiceService.generate(request);
        return ResponseEntity.ok(InvoiceResponse.builder().url(url).build());
    }
}
