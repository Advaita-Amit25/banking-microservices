package com.nagarro.consumer.service;

import com.nagarro.consumer.dto.PaymentDto;
import com.nagarro.consumer.dto.PaymentStatusDto;
import com.nagarro.consumer.util.ACHPaymentCreator;
import com.nagarro.consumer.util.ACHPaymentMapper;
import com.nagarro.consumer.util.ChequePaymentCreator;
import com.nagarro.enums.domain.PaymentStatus;
import com.nagarro.enums.domain.PaymentType;
import com.nagarro.jpa.domain.ACHPayment;
import com.nagarro.jpa.domain.Customer;
import com.nagarro.jpa.domain.Payment;
import com.nagarro.jpa.domain.Vendor;
import com.nagarro.jpa.repo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.Optional;
import java.util.Random;

@Service
public class PaymentService {
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private ACHPaymentRepository achPaymentRepository;
    @Autowired
    private VendorRepository vendorRepository;
    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private PaymentStatusService paymentStatusService;
    @Autowired
    private ChequeRepository chequeRepository;

    @Autowired
    private ChequePaymentCreator chequePaymentCreator;
    @Autowired
    private ACHPaymentCreator achPaymentCreator;

    Random random = new Random();


    @Transactional
    public void acceptAndUpdatePayment(PaymentDto paymentDto) {
        acceptACHPayment(paymentDto);
        updatePaymentStatus(paymentDto);

    }

    @Transactional
    private void updatePaymentStatus(PaymentDto paymentDto) {
        PaymentStatusDto paymentStatusdto = new PaymentStatusDto();
        paymentStatusdto.setId(paymentDto.getPayment().getId());
        PaymentStatus paymentStatus = PaymentStatus.WAITING;
        String status = paymentStatus.name();
        paymentStatusdto.setStatus(status);
        paymentStatusService.acceptPaymentStatus(paymentStatusdto, paymentDto);

    }

    @Transactional
    public void acceptACHPayment(PaymentDto paymentDto) {
        Customer customer = customerRepository.findByCustomerId(paymentDto.getCustomerId());
        ACHPayment achPayment = ACHPaymentMapper.mapToACHPayment(paymentDto, customer);
        achPaymentRepository.save(achPayment);
    }

    @Transactional
    public void sendPaymentToVendor(PaymentStatusDto paymentStatusdto) {
        Optional<Payment> payment = paymentRepository.findById(paymentStatusdto.getId());
        int vendorNumber = payment.get().getVendorNumber();
        Vendor vendorDetails = vendorRepository.findByVendorNumber(vendorNumber);
        Customer customer = customerRepository.findByCustomerId(payment.get().getCustomerId());
        PaymentType vendorPaymentType = PaymentType.valueOf(vendorDetails.getPaymentType());
        payment.get().setPaymentType(vendorPaymentType);
        PaymentStatus paymentStatus = PaymentStatus.ISSUED;
        String status = paymentStatus.name();
        payment.get().setStatus(status);
        paymentRepository.save(payment.get());

        if (vendorPaymentType == PaymentType.CHEQUE) {
            chequePaymentCreator.createAndSaveChequePayment(payment.get(), vendorDetails, customer);
        } else if (vendorPaymentType == PaymentType.ACH) {
            achPaymentCreator.createAndSaveACHPayment(payment.get(), vendorDetails, customer);
        }
    }


}
