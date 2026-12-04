package com.nagarro.apis.rabbitTemplate;

public interface MessageSender {
    void sendMessage(String exchange, String routingKey, Object message);
}
