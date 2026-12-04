package com.nagarro.service;

import com.nagarro.dto.PaymentStatusDto;
import com.nagarro.enums.domain.PaymentType;
import com.nagarro.jpa.domain.EmailTemplates;
import com.nagarro.jpa.domain.Payment;
import com.nagarro.jpa.repo.PaymentRepository;
import com.nagarro.jpa.repo.TemplateRepository;
import org.hibernate.sql.Template;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final EmailService emailService;
    private final TemplateRepository templateRepository;
    private static final String FILE_CONTENT = "C:\\Users\\amitsaini01\\Downloads\\Work anniversary card.pdf";

    @Autowired
    public PaymentService(PaymentRepository paymentRepository, EmailService emailService, TemplateRepository templateRepository) {
        this.paymentRepository = paymentRepository;
        this.emailService = emailService;
        this.templateRepository = templateRepository;
    }

    public void sendNotification(PaymentStatusDto paymentStatusDto) {
        Optional<Payment> paymentOptional = paymentRepository.findById(paymentStatusDto.getId());
        if (paymentOptional.isPresent()) {
            Payment payment = paymentOptional.get();
            String body = "";
            PaymentType paymentType = payment.getPaymentType();
            String payType = paymentType.name();
            List<EmailTemplates> templates = templateRepository.findAll();
            if (payType.equals(templates.get(0).getTemplateType())) {
                body = templates.get(0).getTemplateBody();
            } else if (payType.equals(templates.get(1).getTemplateType())) {
                body = templates.get(1).getTemplateBody();

            }

            String[] cc = {"kumaramit640690@gmail.com", "amitsainipanki@gmail.com"};
            EmailTemplates emailTemplates = new EmailTemplates();
            int id = payment.getId();
            double amount = payment.getAmount();
            String formattedString = String.format(body, id, amount);
            emailService.sendMail(FILE_CONTENT, "amitsaini25112000@gmail.com", cc, "Transaction alert!", formattedString);
            emailTemplates.setTemplateBody(formattedString);

        } else {
            System.out.println("Payment with ID " + paymentStatusDto.getId() + " not found.");
        }
    }
}

