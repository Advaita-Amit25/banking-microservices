package com.nagarro.apis.controller;

import com.nagarro.apis.exceptionHandling.ErrorResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.nagarro.apis.dto.CustomerDto;
import com.nagarro.apis.service.CustomerService;
import com.nagarro.jpa.domain.Customer;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping("/")
    public ResponseEntity<String> addCustomer(@RequestBody CustomerDto customerDto) {
        Customer savedCustomer = customerService.addCustomer(customerDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Customer created successfully with ID: " + savedCustomer.getId());
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<Customer> getCustomer(@PathVariable int customerId) {
        Customer customer = customerService.getCustomer(customerId);
        if (customer != null) {
            return ResponseEntity.ok(customer);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
