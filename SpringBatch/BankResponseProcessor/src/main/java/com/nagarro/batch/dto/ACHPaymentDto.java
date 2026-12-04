package com.nagarro.batch.dto;


import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ACHPaymentDto {
    private int referenceId;
    private int paymentRefId;
    private String SourceAccountNumber;
    private String DestinationAccountNumber;
    private String SourceRoutingNumber;
    private String DestinationRoutingNumber;

    private Double amount;


}
