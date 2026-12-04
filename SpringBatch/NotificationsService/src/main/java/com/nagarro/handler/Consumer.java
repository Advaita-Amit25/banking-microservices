package com.nagarro.handler;


import com.nagarro.dto.PaymentStatusDto;
import com.nagarro.enums.domain.PaymentStatus;
import com.nagarro.service.PaymentService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class Consumer {

    @Autowired
    private PaymentService paymentService;

    @Value("${rabbitmq.queue3}")
    private String mailQueue;


    @RabbitListener(queues = "#{mailQueue}")
    public void consumePaymentStatus(PaymentStatusDto paymentStatusdto) {
        PaymentStatus status = PaymentStatus.valueOf(paymentStatusdto.getStatus());
        if (status == PaymentStatus.PAID) {
            paymentService.sendNotification(paymentStatusdto);
        }

        System.out.println("Message recieved from publisher : " + paymentStatusdto);
    }

}
