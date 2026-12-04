package com.nagarro.config;


import com.nagarro.dto.ChequePaymentDto;
import org.springframework.batch.item.ItemProcessor;

public class ChequePaymentProcessor implements ItemProcessor<ChequePaymentDto, ChequePaymentDto> {
    @Override
    public ChequePaymentDto process(ChequePaymentDto chequePaymentDto) throws Exception {
        return chequePaymentDto;
    }
}
