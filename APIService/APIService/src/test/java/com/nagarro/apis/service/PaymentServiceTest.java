package com.nagarro.apis.service;


import com.nagarro.apis.dto.PaymentDto;
import com.nagarro.apis.dto.PaymentStatusDto;
import com.nagarro.apis.exceptionHandling.MalformedJsonException;
import com.nagarro.apis.rabbitTemplate.MessageSender;
import com.nagarro.jpa.domain.Payment;
import com.nagarro.jpa.repo.PaymentRepository;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.context.SpringBootTest;

import javax.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

//@ExtendWith(MockitoExtension.class)
@RunWith(MockitoJUnitRunner.class)
@SpringBootTest
public class PaymentServiceTest {
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private MessageSender messageSender;


    @InjectMocks
    private PaymentService paymentService;


    @Test
    public void testCreatePayment_Success() {
        // Arrange
        PaymentDto paymentDto = PaymentDto.builder()
                .customerId(123)
                .vendorNumber(456)
                .invoices(new ArrayList<>())
                .build();

        Payment payment = Payment.builder()
                .customerId(123)
                .vendorNumber(456)
                .invoices(new ArrayList<>())
                .build();

        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        // Act
        String savedPayment = paymentService.createPayment(paymentDto);

        Assertions.assertEquals("Success", savedPayment);

        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(messageSender, never()).sendMessage(anyString(), anyString(), any(PaymentDto.class));
    }

    @Test
    public void testCreatePayment_Exception() {
        // Arrange
        PaymentDto paymentDto = PaymentDto.builder()
                .customerId(123)
                .vendorNumber(456)
                .invoices(new ArrayList<>())
                .build();
        doThrow(MalformedJsonException.class).when(paymentRepository).save(any(Payment.class)); // Mock paymentRepository.save() to throw an exception

        // Act and Assert
        Assertions.assertThrows(MalformedJsonException.class, () -> paymentService.createPayment(paymentDto)); // Check if the method throws MalformedJsonException
        verify(paymentRepository, times(1)).save(any(Payment.class)); // Verify that paymentRepository.save() is called once
        verify(messageSender, never()).sendMessage(anyString(), anyString(), any(PaymentDto.class));
    }

    @Test
    public void testUpdatePaymentStatus_Success() {
        // Arrange
        PaymentStatusDto paymentStatusDto = new PaymentStatusDto();
        paymentStatusDto.setId(123);
        paymentStatusDto.setStatus("PAID");

        Payment payment = new Payment();
        payment.setId(123);

        when(paymentRepository.findById(123)).thenReturn(Optional.of(payment));

        // Act
        paymentService.updatePaymentStatus(paymentStatusDto);

        // Assert
        verify(paymentRepository, times(1)).findById(123);
        verify(paymentRepository, times(1)).save(payment);
        verify(messageSender, never()).sendMessage(anyString(), anyString(), any(PaymentStatusDto.class));
    }

    @Test
    public void testUpdatePaymentStatus_InvalidStatus() {
        // Arrange
        PaymentStatusDto paymentStatusDto = new PaymentStatusDto();
        paymentStatusDto.setId(123);
        paymentStatusDto.setStatus("INVALID_STATUS"); // Setting an invalid status

        Payment payment = new Payment();
        payment.setStatus("PAID");
        payment.setId(123);

        when(paymentRepository.findById(123)).thenReturn(Optional.of(payment));

        // Act and Assert
        IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () -> paymentService.updatePaymentStatus(paymentStatusDto));
        Assertions.assertEquals("No enum constant com.nagarro.enums.domain.PaymentStatus.INVALID_STATUS", exception.getMessage());

        verify(paymentRepository, never()).save(any(Payment.class));
        verify(messageSender, never()).sendMessage(anyString(), anyString(), any(PaymentStatusDto.class));
    }

    @Test
    public void testUpdatePaymentStatus_PaymentNotFound() {
        // Arrange
        PaymentStatusDto paymentStatusDto = new PaymentStatusDto();
        paymentStatusDto.setId(123);
        paymentStatusDto.setStatus("PAID");

        when(paymentRepository.findById(123)).thenReturn(Optional.empty());

        // Act and Assert
        EntityNotFoundException exception = Assertions.assertThrows(EntityNotFoundException.class, () -> paymentService.updatePaymentStatus(paymentStatusDto));
        Assertions.assertEquals("Payment with id 123 not found", exception.getMessage());

        verify(paymentRepository, never()).save(any(Payment.class));
        verify(messageSender, never()).sendMessage(anyString(), anyString(), any(PaymentStatusDto.class));
    }


}
