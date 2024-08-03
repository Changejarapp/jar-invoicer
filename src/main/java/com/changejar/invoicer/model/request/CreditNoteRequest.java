package com.changejar.invoicer.model.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreditNoteRequest {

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

    @NotBlank private String creditNoteId;
    @NotBlank private String creditNoteDate;
    @NotBlank private String txnDate;
    private String orderId;
    private String orderDate;

    @NotEmpty
    @Valid
    private List<CreditNoteItem> items;

    @Data
    public static class CreditNoteItem {
        private String materialDescription;
        private String hsnCode;
        @NotBlank private String quantity;
        private String quantityPrecision;
        @NotBlank private String rate;
        @NotBlank private String totalAmount;
        @NotBlank private String netTotal;
        private List<TaxItem> taxItems;
    }
}
