package com.changejar.invoicer.service;

import com.changejar.invoicer.exception.InvoiceGenerationException;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TemplateService {

    private static final Logger log = LoggerFactory.getLogger(TemplateService.class);

    private final Map<String, String> templates = new ConcurrentHashMap<>();

    @PostConstruct
    public void loadTemplates() {
        loadTemplate("sale_invoice", "invoice_format/sale_invoice.html");
        loadTemplate("purchase_invoice", "invoice_format/purchase_invoice.html");
        loadTemplate("delivery_invoice", "invoice_format/delivery_invoice.html");
        loadTemplate("credit_note", "invoice_format/credit_note.html");
    }

    private void loadTemplate(String name, String resourcePath) {
        try {
            ClassPathResource resource = new ClassPathResource(resourcePath);
            try (InputStream is = resource.getInputStream()) {
                templates.put(name, StreamUtils.copyToString(is, StandardCharsets.UTF_8));
                log.info("Loaded template: {}", name);
            }
        } catch (IOException e) {
            throw new InvoiceGenerationException("Failed to load template: " + name, e);
        }
    }

    public String populateTemplate(String templateName, Map<String, String> data) {
        String template = templates.get(templateName);
        if (template == null) {
            throw new InvoiceGenerationException("Template not found: " + templateName);
        }
        for (Map.Entry<String, String> entry : data.entrySet()) {
            template = template.replace(entry.getKey(), entry.getValue() != null ? entry.getValue() : "");
        }
        return template;
    }
}
