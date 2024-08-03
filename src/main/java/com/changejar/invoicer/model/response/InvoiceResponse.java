package com.changejar.invoicer.model.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InvoiceResponse {
    private String url;
}
