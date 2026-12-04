package com.nagarro.batch.config;

import com.nagarro.batch.dto.ACHPaymentDto;
import com.nagarro.batch.dto.PaymentStatusDto;
import com.nagarro.jpa.domain.Payment;
import com.nagarro.jpa.repo.PaymentRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Optional;

@Configuration
@EnableBatchProcessing
public class BatchConfig {
    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private StepBuilderFactory stepBuilderFactory;
    @Autowired
    private JobBuilderFactory jobBuilderFactory;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private WebClient.Builder webClientBuilder;


    public void updateACHPaymentStatus() {
        String updateQuery = "UPDATE ach_payments SET status = 'Paid' WHERE status = 'Sent'";
        jdbcTemplate.update(updateQuery);
    }

    @Bean
    public FlatFileItemReader<ACHPaymentDto> customerReader() {
        ACHPaymentDto dto = new ACHPaymentDto();

        return new FlatFileItemReaderBuilder<ACHPaymentDto>()
                .name("customerReader")
                .resource(new FileSystemResource("src/main/resources/ClearingFile.csv"))
                .linesToSkip(1)
                .lineMapper(lineMapper())
                .build();
    }

    private LineMapper<ACHPaymentDto> lineMapper() {
        DefaultLineMapper<ACHPaymentDto> lineMapper = new DefaultLineMapper<>();
        DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();
        lineTokenizer.setDelimiter(",");
        lineTokenizer.setStrict(false);
        lineTokenizer.setNames("SourceAccountNumber", "DestinationAccountNumber", "SourceRoutingNumber", "DestinationRoutingNumber", "amount", "referenceId", "paymentRefId");
        BeanWrapperFieldSetMapper<ACHPaymentDto> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(ACHPaymentDto.class);
        lineMapper.setLineTokenizer(lineTokenizer);
        lineMapper.setFieldSetMapper(fieldSetMapper);

        return lineMapper;
    }

    @Bean
    public ItemWriter<ACHPaymentDto> customerWriter() {
        return items -> {

            String filePath = "src/main/resources/ClearingFile.csv";
            FileSystemResource fileResource = new FileSystemResource(filePath);
            if (fileResource.exists() && fileResource.getFile().delete()) {
                System.out.println("CSV file deleted successfully.");
            } else {
                System.out.println("Failed to delete CSV file.");
            }
        };
    }

    @Bean
    public ItemWriter<ACHPaymentDto> customerCompositeWriter() {
        return items -> {
            for (ACHPaymentDto item : items) {
                PaymentStatusDto paymentStatusdto = new PaymentStatusDto();
                paymentStatusdto.setId(item.getPaymentRefId());
                Optional<Payment> payment = paymentRepository.findById(item.getPaymentRefId());
                if (payment.isPresent()) {
                    String status = payment.get().getStatus();
                    System.out.println(status);
                    if ("WAITING".equals(status)) {
                        paymentStatusdto.setStatus("FUNDED");
                    } else if ("ISSUED".equals(status)) {
                        paymentStatusdto.setStatus("PAID");
                    }

                }
                System.out.println(paymentStatusdto.getStatus());
                hitExternalApi(paymentStatusdto);
            }
        }
                ;
    }

    private void hitExternalApi(PaymentStatusDto paymentStatusdto) {
        WebClient webClient = webClientBuilder.baseUrl("http://localhost:8086").build();
        webClient.put()
                .uri("/payments/{id}/status", paymentStatusdto.getId())
                .bodyValue(paymentStatusdto)
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    @Bean
    public Step hitExternalApiStep() {
        return stepBuilderFactory.get("hitExternalApiStep")
                .<ACHPaymentDto, ACHPaymentDto>chunk(10)
                .reader(customerReader())
                .writer(customerCompositeWriter())
                .writer(customerWriter())
                .allowStartIfComplete(true)
                .build();
    }

    @Bean
    public Step updateACHPaymentStatusStep() {
        return stepBuilderFactory.get("updateACHPaymentStatusStep")
                .tasklet((contribution, chunkContext) -> {
                    updateACHPaymentStatus();
                    return null;
                })
                .allowStartIfComplete(true)
                .build();
    }

    @Bean
    public Step step1() {
        return stepBuilderFactory.get("step1")
                .<ACHPaymentDto, ACHPaymentDto>chunk(10)
                .reader(customerReader())
                .writer(customerCompositeWriter())
                .allowStartIfComplete(true)
                .build();
    }

    @Bean
    public Job clearBankTransactionsJob() {
        return jobBuilderFactory.get("clearBankTransactionsJob")
                .start(updateACHPaymentStatusStep())
                .next(step1())
                .next(hitExternalApiStep())
                .build();
    }

}
