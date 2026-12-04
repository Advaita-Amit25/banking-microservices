package com.nagarro.apis.controller;

import com.nagarro.apis.dto.VendorDto;
import com.nagarro.apis.service.VendorService;
import com.nagarro.jpa.domain.Vendor;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vendors")
@Api(tags = "Vendor")
public class VendorController {
    @Autowired
    private VendorService vendorService;

    @PostMapping("/")
    public ResponseEntity<Vendor> createVendor(@RequestBody VendorDto vendorDto) {
        Vendor createdVendor = vendorService.createVendor(vendorDto);
        return new ResponseEntity<>(createdVendor, HttpStatus.CREATED);
    }
}
