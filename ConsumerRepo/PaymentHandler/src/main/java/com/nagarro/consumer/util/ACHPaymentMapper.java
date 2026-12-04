package com.nagarro.consumer.util;

import com.nagarro.consumer.dto.PaymentDto;
import com.nagarro.enums.domain.ACHPaymentStatus;
import com.nagarro.enums.domain.PaymentStatus;
import com.nagarro.jpa.domain.ACHPayment;
import com.nagarro.jpa.domain.Customer;

public class ACHPaymentMapper {
    public static ACHPayment mapToACHPayment(PaymentDto paymentDto, Customer customer) {
        ACHPayment achPayment = new ACHPayment();
        achPayment.setPayment(paymentDto.getPayment());
        achPayment.setFromAccount(customer.getFundAccount());
        achPayment.setToAccount(customer.getFboAccount());
        System.out.println(paymentDto.getAmount());
        achPayment.setAmount(paymentDto.getAmount());
        ACHPaymentStatus achPaymentStatus = ACHPaymentStatus.CREATED;
        String status = achPaymentStatus.name();
        achPayment.setStatus(status);
        return achPayment;
    }
}
