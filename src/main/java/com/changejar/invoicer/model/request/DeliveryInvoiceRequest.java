package com.changejar.invoicer.model.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class DeliveryInvoiceRequest {

    // Supplier / company info
    @NotBlank private String companyName;
    @NotBlank private String address;
    @NotBlank private String city;
    @NotBlank private String state;
    @NotBlank private String pinCode;
    private String panNumber;
    private String gstNumber;
    private String cinNumber;
    @NotBlank private String userId;
    @NotBlank private String tenantId;

    // Challan header
    @NotBlank private String challanId;
    @NotBlank private String txnDate;
    private String orderId;

    // Supplier address block
    private String supplierAddress;
    private String supplierCity;
    private String supplierState;
    private String supplierPinCode;

    // Billing address
    private String billingUserName;
    private String billingAddress;
    private String billingCity;
    private String billingState;
    private String billingPinCode;
    private String billingPhone;

    // Shipping address
    private String shippingUserName;
    private String shippingAddress;
    private String shippingCity;
    private String shippingState;
    private String shippingPinCode;
    private String shippingPhone;

    @NotEmpty
    @Valid
    private List<DeliveryInvoiceItem> items;

    @Data
    public static class DeliveryInvoiceItem {
        @NotBlank private String materialName;
        private String hsnCode;
        @NotBlank private String quantity;
        @NotBlank private String weight;
        @NotBlank private String rate;
        @NotBlank private String totalAmount;
        @NotBlank private String netTotal;
        private String taxDescriptionBlock;
        private String taxRateBlock;
    }
}
