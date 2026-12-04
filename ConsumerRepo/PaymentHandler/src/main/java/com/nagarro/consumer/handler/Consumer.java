package com.nagarro.consumer.handler;

import com.nagarro.consumer.dto.PaymentDto;
import com.nagarro.consumer.dto.PaymentStatusDto;
import com.nagarro.consumer.service.PaymentService;
import com.nagarro.enums.domain.PaymentStatus;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Consumer {

    @Autowired
    private PaymentService paymentService;
    @Value("${rabbitmq.queue}")
    private String queue;
    @Value("${rabbitmq.queue2}")
    private String queue2;


    @RabbitListener(queues = "#{@queue}")
    public void consumePaymentStatus(PaymentDto paymentDto) {
        paymentService.acceptAndUpdatePayment(paymentDto);
        System.out.println("Message recieved from publisher : " + paymentDto);
    }

    @RabbitListener(queues = "#{@queue2}")
    public void consumePaymentStatus(PaymentStatusDto paymentStatusdto) {//TODO USE PAYMENTDTO HERE
        PaymentStatus status = PaymentStatus.valueOf(paymentStatusdto.getStatus());
        if (status == PaymentStatus.FUNDED) {
            paymentService.sendPaymentToVendor(paymentStatusdto);


        }

        System.out.println("Message recieved from publisher : " + paymentStatusdto);
    }

}
