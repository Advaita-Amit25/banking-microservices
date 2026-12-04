package com.nagarro.apis.dto;

public class VendorDto {
    private int vendorNumber;
    private String name;
    private int phone;
    private String email;
    private String paymentType;
    private AddressDto address;
    private AccountDto account;

    public AccountDto getAccount() {
        return account;
    }

    public void setAccount(AccountDto account) {
        this.account = account;
    }

    public int getVendorNumber() {
        return vendorNumber;
    }

    public String getName() {
        return name;
    }

    public int getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public AddressDto getAddress() {
        return address;
    }

    public void setVendorNumber(int vendorNumber) {
        this.vendorNumber = vendorNumber;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(int phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public void setAddress(AddressDto address) {
        this.address = address;
    }
}
