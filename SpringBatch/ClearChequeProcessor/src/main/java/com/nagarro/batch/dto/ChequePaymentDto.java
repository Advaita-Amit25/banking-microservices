package com.nagarro.batch.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ChequePaymentDto {
    private int id;
    private int paymentRefId;
    private String vendorBankName;
    private String fboAccountNumber;
    private String vendorAccountNumber;
    private String fboRoutingNumber;
    private String vendorRoutingNumber;
    private Double amount;

}
