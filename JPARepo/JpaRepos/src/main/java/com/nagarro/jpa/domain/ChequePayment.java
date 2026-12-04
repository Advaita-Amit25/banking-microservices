package com.nagarro.jpa.domain;

import com.sun.istack.NotNull;

import javax.persistence.*;
import java.sql.Timestamp;

@Entity
public class ChequePayment {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    private int chequeNumber;
    private String status;
    @OneToOne
    @JoinColumn(name = "fbo_account_id")
    private Account FBOAccount;

    @OneToOne
    @JoinColumn(name = "vendor_account_id")
    private Account vendorAccount;
    @OneToOne
    @JoinColumn(name = "payment_ref_id")
    private Payment payment;

    @NotNull
    private String VendorName;
    private double amount;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getChequeNumber() {
        return chequeNumber;
    }

    public void setChequeNumber(int chequeNumber) {
        this.chequeNumber = chequeNumber;
    }

    public Account getFBOAccount() {
        return FBOAccount;
    }

    public void setFBOAccount(Account FBOAccount) {
        this.FBOAccount = FBOAccount;
    }

    public Account getVendorAccount() {
        return vendorAccount;
    }

    public void setVendorAccount(Account vendorAccount) {
        this.vendorAccount = vendorAccount;
    }

    public String getVendorName() {
        return VendorName;
    }

    public void setVendorName(String vendorName) {
        VendorName = vendorName;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public ChequePayment() {
    }


    @PrePersist
    protected void onCreate() {
        createdAt = new Timestamp(System.currentTimeMillis());
        updatedAt = new Timestamp(System.currentTimeMillis());
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = new Timestamp(System.currentTimeMillis());
    }
}
