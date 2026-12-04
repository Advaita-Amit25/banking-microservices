package com.nagarro.consumer.service;

import com.nagarro.consumer.dto.PaymentDto;
import com.nagarro.consumer.dto.PaymentStatusDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class PaymentStatusService {
    @Autowired
    private WebClient.Builder webClientBuilder;

    public void acceptPaymentStatus(PaymentStatusDto paymentStatusdto, PaymentDto paymentDto) {
        WebClient webClient = webClientBuilder.baseUrl("http://localhost:8086/payments").build();

        // Construct the URI with the payment ID and "status"
        String uri = "/" + paymentDto.getPayment().getId() + "/status";


        webClient.put()
                .uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(paymentStatusdto))
                .retrieve()
                .bodyToMono(Void.class)
                .subscribe();

    }
}
