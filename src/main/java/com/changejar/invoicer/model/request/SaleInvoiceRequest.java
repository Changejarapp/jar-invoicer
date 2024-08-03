package com.changejar.invoicer.model.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class SaleInvoiceRequest {

    // Company info (repeated on each page)
    @NotBlank private String companyName;
    @NotBlank private String address;
    @NotBlank private String city;
    @NotBlank private String state;
    @NotBlank private String pinCode;
    private String panNumber;
    private String gstNumber;
    private String cinNumber;
    @NotBlank private String userId;
    private String userName;
    private String phoneNumber;
    private String nameVisibility;
    private String phoneVisibility;

    // Invoice header
    @NotBlank private String invoiceId;
    @NotBlank private String txnDate;
    private String orderId;

    @NotEmpty
    @Valid
    private List<SaleInvoiceItem> items;

    @Data
    public static class SaleInvoiceItem {
        @NotBlank private String material;
        private String materialDescription;
        private String hsnCode;
        @NotBlank private String quantity;
        private String quantityPrecision;
        @NotBlank private String rate;
        @NotBlank private String totalAmount;
        @NotBlank private String netTotal;
        private String taxDescription;
        private String taxAmount;
        private List<TaxItem> taxItems;
    }
}
