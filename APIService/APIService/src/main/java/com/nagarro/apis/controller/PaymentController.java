package com.nagarro.apis.controller;

import com.nagarro.apis.dto.PaymentDto;
import com.nagarro.apis.dto.PaymentStatusDto;
import com.nagarro.apis.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    @Autowired
    private PaymentService paymentService;

    @PostMapping("/")
    public String createPayment(@RequestBody PaymentDto paymentDto)  {
        return paymentService.createPayment(paymentDto);

    }
    @PutMapping("/{id}/status")
    public void updatePaymentStatus(@PathVariable int id, @RequestBody PaymentStatusDto paymentStatusdto) {
        paymentStatusdto.setId(id);
        paymentService.updatePaymentStatus(paymentStatusdto);
    }


}
