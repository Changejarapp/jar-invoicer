package com.changejar.invoicer.service;

import com.changejar.invoicer.exception.InvoiceGenerationException;
import com.changejar.invoicer.model.request.TaxItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class PdfClientService {

    private static final Logger log = LoggerFactory.getLogger(PdfClientService.class);

    private final RestClient restClient;

    public PdfClientService(@Qualifier("pdfRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public byte[] generatePdf(List<String> pages) {
        log.info("Requesting PDF generation for {} page(s)", pages.size());
        try {
            return restClient.post()
                    .uri("/api/v1/pdf")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("pages", pages))
                    .retrieve()
                    .body(byte[].class);
        } catch (Exception e) {
            throw new InvoiceGenerationException("PDF generation service call failed: " + e.getMessage(), e);
        }
    }
}
