package com.nagarro.apis.service;

import com.nagarro.apis.dto.AccountDto;
import com.nagarro.apis.dto.AddressDto;
import com.nagarro.apis.dto.VendorDto;
import com.nagarro.apis.exceptionHandling.MalformedJsonException;
import com.nagarro.apis.util.VendorMapper;
import com.nagarro.jpa.domain.Account;
import com.nagarro.jpa.domain.Addresses;
import com.nagarro.jpa.domain.Vendor;
import com.nagarro.jpa.repo.AccountRepository;
import com.nagarro.jpa.repo.AddressesRepository;
import com.nagarro.jpa.repo.VendorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@Service
public class VendorService {

    @Autowired
    private VendorRepository vendorRepository;
    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AddressesRepository addressRepository;

    public Vendor createVendor(VendorDto vendorDTO) {
        try {
            Vendor vendor = VendorMapper.mapToEntity(vendorDTO);
            return vendorRepository.save(vendor);
        } catch (Exception ex) {
            throw new MalformedJsonException();
        }
    }
}