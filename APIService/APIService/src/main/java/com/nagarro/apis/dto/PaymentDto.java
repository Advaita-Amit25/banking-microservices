package com.nagarro.apis.dto;

import com.nagarro.enums.domain.PaymentType;
import com.nagarro.jpa.domain.Payment;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.List;
@Builder
@AllArgsConstructor
public class PaymentDto {
    private Payment payment;

    private int customerId;
    private int vendorNumber;
    private double amount;
    private PaymentType paymentType;
    private String status;

    private List<InvoiceDto> invoices;


    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getVendorNumber() {
        return vendorNumber;
    }

    public void setVendorNumber(int vendorNumber) {
        this.vendorNumber = vendorNumber;
    }

    public double getAmount() {
        return amount;
    }





    public PaymentDto() {
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public PaymentType getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(PaymentType paymentType) {
        this.paymentType = paymentType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<InvoiceDto> getInvoices() {
        return invoices;
    }

    public void setInvoices(List<InvoiceDto> invoices) {
        this.invoices = invoices;
    }



    @Override
    public String toString() {
        return "PaymentDto{" +
                "payment=" + payment +
                ", customerId=" + customerId +
                ", vendorNumber=" + vendorNumber +
                ", amount=" + amount +
                ", paymentType=" + paymentType +
                ", status='" + status + '\'' +
                ", invoices=" + invoices +
                '}';
    }
}
