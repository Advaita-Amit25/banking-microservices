package com.nagarro.batch.config;

import com.nagarro.batch.dto.ChequePaymentDto;
import org.springframework.batch.item.ItemProcessor;

public class ChequePaymentProcessor implements ItemProcessor<ChequePaymentDto, ChequePaymentDto> {
    @Override
    public ChequePaymentDto process(ChequePaymentDto chequePaymentDto) throws Exception {
        return chequePaymentDto;
    }
}
