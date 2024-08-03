package com.changejar.invoicer.model.request;

import lombok.Data;

@Data
public class TaxItem {
    private String description;
    private String amount;
}
