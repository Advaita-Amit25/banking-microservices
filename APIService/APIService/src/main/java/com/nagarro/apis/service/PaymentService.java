package com.nagarro.apis.service;

import com.nagarro.apis.dto.PaymentDto;
import com.nagarro.apis.exceptionHandling.MalformedJsonException;
import com.nagarro.apis.rabbitTemplate.MessageSender;
import com.nagarro.apis.util.PaymentMapper;
import com.nagarro.apis.dto.PaymentStatusDto;
import com.nagarro.enums.domain.PaymentStatus;
import com.nagarro.jpa.domain.Payment;
import com.nagarro.jpa.repo.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import java.util.Optional;

@Service
public class PaymentService {
    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private RabbitTemplate template;
    @Value("${rabbitmq.exchange}")
    private String exchange;
    @Autowired
    private MessageSender messageSender;

    @Value("${rabbitmq.routingKey}")
    private String routingKey;
    @Value("${rabbitmq.routingKey2}")
    private String routingKey2;
    @Value("${rabbitmq.routingKey3}")
    private String routingKey3;

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);


    public String createPayment(PaymentDto paymentDto) {
        try {
            PaymentStatus paymentStatus = PaymentStatus.CREATED;
            String status = paymentStatus.name();
            paymentDto.setStatus(status);
            Payment payment = PaymentMapper.mapToPayment(paymentDto);
            paymentRepository.save(payment);
            paymentDto.setAmount(payment.getAmount());
            paymentDto.setPayment(payment);
        } catch (Exception ex) {
            throw new MalformedJsonException();
        }

        messageSender.sendMessage(exchange, routingKey, paymentDto);
        return "Success";

    }

    public void updatePaymentStatus(PaymentStatusDto paymentStatusdto) {
        Optional<Payment> optionalPayment = paymentRepository.findById(paymentStatusdto.getId());
        if (optionalPayment.isPresent()) {
            Payment payment = optionalPayment.get();
            String statusString = paymentStatusdto.getStatus();

            PaymentStatus newStatus = PaymentStatus.valueOf(statusString.toUpperCase());

            if (newStatus == PaymentStatus.CREATED || newStatus == PaymentStatus.WAITING ||
                    newStatus == PaymentStatus.FUNDED || newStatus == PaymentStatus.ISSUED ||
                    newStatus == PaymentStatus.PAID) {

                payment.setStatus(String.valueOf(newStatus));
            } else {
                throw new IllegalArgumentException("Invalid status provided");
            }

            paymentRepository.save(payment);
            if (newStatus == PaymentStatus.PAID) {
                messageSender.sendMessage(exchange, routingKey3, paymentStatusdto);
            } else {
                messageSender.sendMessage(exchange, routingKey2, paymentStatusdto);
            }


        } else {

            throw new EntityNotFoundException("Payment with id " + paymentStatusdto.getId() + " not found");
        }

    }



}




