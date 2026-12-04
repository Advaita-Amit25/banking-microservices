package com.nagarro.apis.util;

import com.nagarro.apis.dto.AccountDto;
import com.nagarro.apis.dto.CustomerDto;
import com.nagarro.jpa.domain.Account;
import com.nagarro.jpa.domain.Customer;

public class CustomerMapper {

    public static Customer mapToEntity(CustomerDto customerDto) {
        Customer customer = new Customer();
        customer.setCustomerId(customerDto.getCustomerId());
        customer.setName(customerDto.getName());
        customer.setPhone(customerDto.getPhone());
        customer.setEmail(customerDto.getEmail());
        customer.setFundAccount(mapToEntity(customerDto.getFundAccount()));
        customer.setFboAccount(mapToEntity(customerDto.getFboAccount()));
        return customer;
    }

    public static Account mapToEntity(AccountDto accountDto) {
        Account account = new Account();
        account.setAccountNumber(accountDto.getAccountNumber());
        account.setRoutingNumber(accountDto.getRoutingNumber());
        account.setBankName(accountDto.getBankName());
        return account;
    }
}
