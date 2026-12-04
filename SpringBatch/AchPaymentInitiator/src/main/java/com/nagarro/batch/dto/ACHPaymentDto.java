package com.nagarro.batch.dto;


import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ACHPaymentDto {
    private int id;
    private int paymentRefId;
    private String fromAccountNumber;
    private String toAccountNumber;
    private String fromRoutingNumber;
    private String toRoutingNumber;
    private String status;
    private Double amount;


}
