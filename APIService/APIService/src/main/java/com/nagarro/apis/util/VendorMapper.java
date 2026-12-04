package com.nagarro.apis.util;

import com.nagarro.apis.dto.AccountDto;
import com.nagarro.apis.dto.AddressDto;
import com.nagarro.apis.dto.VendorDto;
import com.nagarro.jpa.domain.Account;
import com.nagarro.jpa.domain.Addresses;
import com.nagarro.jpa.domain.Vendor;

public class VendorMapper {

    public static Vendor mapToEntity(VendorDto vendorDto) {
        Vendor vendor = new Vendor();
        vendor.setVendorNumber(vendorDto.getVendorNumber());
        vendor.setName(vendorDto.getName());
        vendor.setPhone(vendorDto.getPhone());
        vendor.setEmail(vendorDto.getEmail());
        vendor.setPaymentType(vendorDto.getPaymentType());
        vendor.setAddress(mapToEntity(vendorDto.getAddress()));
        vendor.setAccount(mapToEntity(vendorDto.getAccount()));
        return vendor;
    }

    public static Addresses mapToEntity(AddressDto addressDto) {
        Addresses address = new Addresses();
        address.setAddressLine1(addressDto.getAddressLine1());
        address.setAddressLine2(addressDto.getAddressLine2());
        address.setCity(addressDto.getCity());
        address.setState(addressDto.getState());
        address.setZip(addressDto.getZip());
        address.setCountry(addressDto.getCountry());
        return address;
    }

    public static Account mapToEntity(AccountDto accountDto) {
        Account account = new Account();
        account.setAccountNumber(accountDto.getAccountNumber());
        account.setBankName(accountDto.getBankName());
        account.setRoutingNumber(accountDto.getRoutingNumber());
        return account;
    }
}
