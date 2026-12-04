package com.nagarro.apis.dto;

import java.util.Date;

public class InvoiceDto {
    private int invoiceNumber;
    private double netAmount;
    private Date invoiceDate;

    public int getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(int invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public double getNetAmount() {
        return netAmount;
    }

    public void setNetAmount(double netAmount) {
        this.netAmount = netAmount;
    }

    public Date getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(Date invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    @Override
    public String toString() {
        return "InvoiceDto{" +
                "invoiceNumber=" + invoiceNumber +
                ", amount=" + netAmount +
                ", invoiceDate=" + invoiceDate +
                '}';
    }
}
