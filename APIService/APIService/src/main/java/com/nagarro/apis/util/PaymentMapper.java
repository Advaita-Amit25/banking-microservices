package com.nagarro.apis.util;

import com.nagarro.apis.dto.InvoiceDto;
import com.nagarro.apis.dto.PaymentDto;
import com.nagarro.jpa.domain.Invoices;
import com.nagarro.jpa.domain.Payment;


import java.util.ArrayList;
import java.util.List;

public class PaymentMapper {
    public static Payment mapToPayment(PaymentDto paymentDto) {
        Payment payment = new Payment();
        double totalAmount = 0.0;
        payment.setCustomerId(paymentDto.getCustomerId());
        List<Invoices> invoicesList = new ArrayList<>();
        for (InvoiceDto invoiceDto : paymentDto.getInvoices()) {
            Invoices invoices = new Invoices();
            invoices.setInvoiceNumber(invoiceDto.getInvoiceNumber());
            invoices.setNetAmount(invoiceDto.getNetAmount());
            totalAmount+=invoiceDto.getNetAmount();
            invoices.setInvoiceDate(invoiceDto.getInvoiceDate());
            invoices.setPayment(payment);
            invoicesList.add(invoices);

        }

        payment.setAmount(totalAmount);
        payment.setStatus(paymentDto.getStatus());
        payment.setVendorNumber(paymentDto.getVendorNumber());
        payment.setPaymentType(paymentDto.getPaymentType());

        return payment;
    }


}
