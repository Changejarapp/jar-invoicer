package com.changejar.invoicer.controller;

import com.changejar.invoicer.model.request.CreditNoteRequest;
import com.changejar.invoicer.model.response.InvoiceResponse;
import com.changejar.invoicer.service.CreditNoteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/invoice/credit-note")
public class CreditNoteController {

    private final CreditNoteService creditNoteService;

    public CreditNoteController(CreditNoteService creditNoteService) {
        this.creditNoteService = creditNoteService;
    }

    @PostMapping
    public ResponseEntity<InvoiceResponse> generate(@Valid @RequestBody CreditNoteRequest request) {
        String url = creditNoteService.generate(request);
        return ResponseEntity.ok(InvoiceResponse.builder().url(url).build());
    }
}
