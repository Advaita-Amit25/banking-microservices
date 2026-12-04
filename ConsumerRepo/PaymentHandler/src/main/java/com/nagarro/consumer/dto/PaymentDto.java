package com.nagarro.consumer.dto;

import com.nagarro.enums.domain.PaymentType;
import com.nagarro.jpa.domain.Payment;

public class PaymentDto {
    private int customerId;
    private int vendorNumber;
    private double amount;
    private Payment payment;
    private PaymentType paymentType;
    private String status;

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

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public double getAmount() {
        return amount;
    }
    public void setAmount(double amount) {
        this.amount = amount;
    }

    public PaymentDto() {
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

    @Override
    public String toString() {
        return "PaymentDto{" +
                ", customerId=" + customerId +
                ", vendorNumber=" + vendorNumber +
                ", amount=" + amount +
                ", paymentType=" + paymentType +
                ", status='" + status + '\'' +
                '}';
    }
}
