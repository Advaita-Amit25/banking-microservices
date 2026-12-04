package com.nagarro.consumer.util;

import com.nagarro.enums.domain.PaymentStatus;
import com.nagarro.jpa.domain.ChequePayment;
import com.nagarro.jpa.domain.Customer;
import com.nagarro.jpa.domain.Payment;
import com.nagarro.jpa.domain.Vendor;
import com.nagarro.jpa.repo.ChequeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class ChequePaymentCreator {
    @Autowired
    private ChequeRepository chequeRepository;

    Random random = new Random();

    public void createAndSaveChequePayment(Payment payment, Vendor vendorDetails, Customer customer) {
        ChequePayment chequePayment = new ChequePayment();
        chequePayment.setChequeNumber(random.nextInt(900000) + 100000);
        chequePayment.setAmount(payment.getAmount());
        chequePayment.setVendorName(vendorDetails.getName());
        chequePayment.setFBOAccount(customer.getFboAccount());
        chequePayment.setVendorAccount(vendorDetails.getAccount());
        PaymentStatus paymentStatus = PaymentStatus.CREATED;
        chequePayment.setStatus(paymentStatus.name());
        chequePayment.setPayment(payment);
        chequeRepository.save(chequePayment);
    }
}
