package com.nagarro.consumer.util;

import com.nagarro.enums.domain.PaymentStatus;
import com.nagarro.jpa.domain.ACHPayment;
import com.nagarro.jpa.domain.Customer;
import com.nagarro.jpa.domain.Payment;
import com.nagarro.jpa.domain.Vendor;
import com.nagarro.jpa.repo.ACHPaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ACHPaymentCreator {

    @Autowired
    private ACHPaymentRepository achPaymentRepository;

    public void createAndSaveACHPayment(Payment payment, Vendor vendorDetails, Customer customer) {
        ACHPayment achPayment = new ACHPayment();
        achPayment.setPayment(payment);
        achPayment.setAmount(payment.getAmount());
        achPayment.setFromAccount(customer.getFboAccount());
        achPayment.setToAccount(vendorDetails.getAccount());
        PaymentStatus paymentStatus = PaymentStatus.CREATED;
        achPayment.setStatus(paymentStatus.name());
        achPaymentRepository.save(achPayment);
    }
}
