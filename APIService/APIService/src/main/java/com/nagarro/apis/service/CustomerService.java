package com.nagarro.apis.service;

import com.nagarro.apis.exceptionHandling.CustomerNotFoundException;
import com.nagarro.apis.exceptionHandling.MalformedJsonException;
import com.nagarro.apis.util.CustomerMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.nagarro.apis.dto.CustomerDto;
import com.nagarro.jpa.domain.Customer;
import com.nagarro.jpa.repo.AccountRepository;
import com.nagarro.jpa.repo.CustomerRepository;
@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    public Customer addCustomer(CustomerDto customerDto) {
        try {
            Customer customer = CustomerMapper.mapToEntity(customerDto);
            return customerRepository.save(customer);
        } catch (Exception ex) {
            logger.error("error Occured!!!!",ex);
            throw new MalformedJsonException();
        }

    }

    public Customer getCustomer(int customerId) {
        Customer customer = customerRepository.findByCustomerId(customerId);
        if (customer == null) {
            throw new CustomerNotFoundException("Customer with ID " + customerId + " not found");
        }
        return customer;
    }

}
