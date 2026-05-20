package com.changejar.invoicer.service;

import com.changejar.invoicer.model.request.DeliveryInvoiceRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DeliveryInvoiceService {

    private static final String TEMPLATE = "delivery_invoice";
    private static final String S3_FOLDER = "delivery-invoices";

    private final TemplateService templateService;
    private final PdfClientService pdfClientService;
    private final S3Service s3Service;

    public DeliveryInvoiceService(TemplateService templateService,
                                  PdfClientService pdfClientService,
                                  S3Service s3Service) {
        this.templateService = templateService;
        this.pdfClientService = pdfClientService;
        this.s3Service = s3Service;
    }

    public byte[] generateBytes(DeliveryInvoiceRequest request) {
        List<String> pages = new ArrayList<>();
        for (DeliveryInvoiceRequest.DeliveryInvoiceItem item : request.getItems()) {
            pages.add(templateService.populateTemplate(TEMPLATE, buildPlaceholders(request, item)));
        }
        return pdfClientService.generatePdf(pages);
    }

    public String generate(DeliveryInvoiceRequest request) {
        byte[] pdfBytes = generateBytes(request);
        String relativeKey = S3_FOLDER + "/" + request.getTenantId() + "/"
                + UUID.randomUUID().toString().replace("-", "") + ".pdf";
        return s3Service.upload(pdfBytes, relativeKey);
    }

    private Map<String, String> buildPlaceholders(DeliveryInvoiceRequest req,
                                                   DeliveryInvoiceRequest.DeliveryInvoiceItem item) {
        Map<String, String> data = new HashMap<>();

        // Company / supplier info
        data.put("#companyName#", req.getCompanyName());
        data.put("#address#", req.getAddress());
        data.put("#city#", req.getCity());
        data.put("#state#", req.getState());
        data.put("#pinCode#", req.getPinCode());
        data.put("#panNumber#", orEmpty(req.getPanNumber()));
        data.put("#gstNumber#", orEmpty(req.getGstNumber()));
        data.put("#cinNumber#", orEmpty(req.getCinNumber()));
        data.put("#userId#", req.getUserId());

        // Supplier address block
        data.put("#supplierAddress#", orEmpty(req.getSupplierAddress()));
        data.put("#supplierCity#", orEmpty(req.getSupplierCity()));
        data.put("#supplierState#", orEmpty(req.getSupplierState()));
        data.put("#supplierPinCode#", orEmpty(req.getSupplierPinCode()));

        // Challan header
        data.put("#challanId#", req.getChallanId());
        data.put("#txnDate#", req.getTxnDate());
        data.put("#orderId#", orEmpty(req.getOrderId()));

        // Billing address
        data.put("#billingUserName#", orEmpty(req.getBillingUserName()));
        data.put("#billingAddress#", orEmpty(req.getBillingAddress()));
        data.put("#billingCity#", orEmpty(req.getBillingCity()));
        data.put("#billingState#", orEmpty(req.getBillingState()));
        data.put("#billingPinCode#", orEmpty(req.getBillingPinCode()));
        data.put("#billingPhone#", orEmpty(req.getBillingPhone()));

        // Shipping address
        data.put("#shippingUserName#", orEmpty(req.getShippingUserName()));
        data.put("#shippingAddress#", orEmpty(req.getShippingAddress()));
        data.put("#shippingCity#", orEmpty(req.getShippingCity()));
        data.put("#shippingState#", orEmpty(req.getShippingState()));
        data.put("#shippingPinCode#", orEmpty(req.getShippingPinCode()));
        data.put("#shippingPhone#", orEmpty(req.getShippingPhone()));

        // Item
        data.put("#materialName#", item.getMaterialName());
        data.put("#hsnCode#", orEmpty(item.getHsnCode()));
        data.put("#quantity#", item.getQuantity());
        data.put("#weight#", item.getWeight());
        data.put("#rate#", item.getRate());
        data.put("#totalAmount#", item.getTotalAmount());
        data.put("#netTotal#", item.getNetTotal());
        data.put("#TAX_DESCRIPTION_BLOCK#", orEmpty(item.getTaxDescriptionBlock()));
        data.put("#TAX_RATE_BLOCK#", orEmpty(item.getTaxRateBlock()));

        return data;
    }

    private String orEmpty(String value) {
        return value != null ? value : "";
    }
}
