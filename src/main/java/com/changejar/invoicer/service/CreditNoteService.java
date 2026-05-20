package com.changejar.invoicer.service;

import com.changejar.invoicer.model.request.CreditNoteRequest;
import com.changejar.invoicer.model.request.TaxItem;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class CreditNoteService {

    private static final String TEMPLATE = "credit_note";
    // Credit notes share the purchase-invoices folder, matching jar-digigold behaviour
    private static final String S3_FOLDER = "purchase-invoices";

    private final TemplateService templateService;
    private final PdfClientService pdfClientService;
    private final S3Service s3Service;

    public CreditNoteService(TemplateService templateService,
                             PdfClientService pdfClientService,
                             S3Service s3Service) {
        this.templateService = templateService;
        this.pdfClientService = pdfClientService;
        this.s3Service = s3Service;
    }

    public byte[] generateBytes(CreditNoteRequest request) {
        List<String> pages = new ArrayList<>();
        for (CreditNoteRequest.CreditNoteItem item : request.getItems()) {
            pages.add(templateService.populateTemplate(TEMPLATE, buildPlaceholders(request, item)));
        }
        return pdfClientService.generatePdf(pages);
    }

    public String generate(CreditNoteRequest request) {
        byte[] pdfBytes = generateBytes(request);
        String relativeKey = S3_FOLDER + "/" + UUID.randomUUID().toString().replace("-", "") + ".pdf";
        return s3Service.upload(pdfBytes, relativeKey);
    }

    private Map<String, String> buildPlaceholders(CreditNoteRequest req,
                                                   CreditNoteRequest.CreditNoteItem item) {
        Map<String, String> data = new HashMap<>();

        data.put("#companyName#", req.getCompanyName());
        data.put("#address#", req.getAddress());
        data.put("#city#", req.getCity());
        data.put("#state#", req.getState());
        data.put("#pinCode#", req.getPinCode());
        data.put("#panNumber#", orEmpty(req.getPanNumber()));
        data.put("#gstNumber#", orEmpty(req.getGstNumber()));
        data.put("#cinNumber#", orEmpty(req.getCinNumber()));
        data.put("#userId#", req.getUserId());
        data.put("#userName#", orEmpty(req.getUserName()));
        data.put("#phoneNumber#", orEmpty(req.getPhoneNumber()));
        data.put("#nameVisibility#", orEmpty(req.getNameVisibility()));
        data.put("#phoneVisibility#", orEmpty(req.getPhoneVisibility()));

        data.put("#creditNoteId#", req.getCreditNoteId());
        data.put("#creditNoteDate#", req.getCreditNoteDate());
        data.put("#txnDate#", req.getTxnDate());
        data.put("#orderId#", orEmpty(req.getOrderId()));
        data.put("#orderDate#", orEmpty(req.getOrderDate()));

        data.put("#materialDescription#", orEmpty(item.getMaterialDescription()));
        data.put("#hsnCode#", orEmpty(item.getHsnCode()));
        data.put("#quantity#", item.getQuantity());
        data.put("#quantity_precision#", orEmpty(item.getQuantityPrecision()));
        data.put("#rate#", item.getRate());
        data.put("#totalAmount#", item.getTotalAmount());
        data.put("#netTotal#", item.getNetTotal());

        if (item.getTaxItems() != null) {
            for (int i = 0; i < item.getTaxItems().size(); i++) {
                TaxItem tax = item.getTaxItems().get(i);
                data.put("#tax_" + (i + 1) + "_description#", orEmpty(tax.getDescription()));
                data.put("#tax_" + (i + 1) + "_amount#", orEmpty(tax.getAmount()));
            }
        }

        return data;
    }

    private String orEmpty(String value) {
        return value != null ? value : "";
    }
}
