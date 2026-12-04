package com.nagarro.jpa.domain;

import javax.persistence.*;
import java.util.Date;

@Entity
public class Invoices {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;
    private int invoiceNumber;
    private double netAmount;
    private Date invoiceDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "payment_id")
    private Payment payment;


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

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


    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public Date getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(Date invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public Invoices(int id, int invoiceNumber, double netAmount, Date invoiceDate) {
        this.id = id;
        this.invoiceNumber = invoiceNumber;
        this.netAmount = netAmount;
        this.invoiceDate = invoiceDate;
    }

    public Invoices() {
    }
}
