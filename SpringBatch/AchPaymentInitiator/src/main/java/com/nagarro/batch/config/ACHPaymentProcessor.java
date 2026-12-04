package com.nagarro.batch.config;

import com.nagarro.batch.dto.ACHPaymentDto;
import org.springframework.batch.item.ItemProcessor;

public class ACHPaymentProcessor implements ItemProcessor<ACHPaymentDto, ACHPaymentDto> {
    @Override
    public ACHPaymentDto process(ACHPaymentDto achPaymentDTO) throws Exception {
        return achPaymentDTO;
    }
}
