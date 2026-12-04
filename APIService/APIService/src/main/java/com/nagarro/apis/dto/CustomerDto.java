package com.nagarro.apis.dto;

public class CustomerDto {
    private int customerId;
    private String name;
    private int phone;
    private String email;
    private AccountDto fundAccount;
    private AccountDto fboAccount;

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPhone() {
        return phone;
    }

    public void setPhone(int phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public AccountDto getFundAccount() {
        return fundAccount;
    }

    public void setFundAccount(AccountDto fundAccount) {
        this.fundAccount = fundAccount;
    }

    public AccountDto getFboAccount() {
        return fboAccount;
    }

    public void setFboAccount(AccountDto fboAccount) {
        this.fboAccount = fboAccount;
    }

    public CustomerDto() {
        super();
        // TODO Auto-generated constructor stub
    }

}
