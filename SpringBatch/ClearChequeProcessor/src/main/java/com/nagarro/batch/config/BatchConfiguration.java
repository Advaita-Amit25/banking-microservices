package com.nagarro.batch.config;


import com.nagarro.batch.dto.ChequePaymentDto;
import com.nagarro.batch.dto.PaymentStatusDto;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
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

import javax.sql.DataSource;
import java.sql.ResultSet;

@Configuration
@EnableBatchProcessing
public class BatchConfiguration {

    @Autowired
    private JobBuilderFactory jobBuilderFactory;

    @Autowired
    private StepBuilderFactory stepBuilderFactory;
    @Autowired
    private DataSource dataSource;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private WebClient.Builder webClientBuilder;

    public void updateChequePaymentStatus() {
        String updateQuery = "UPDATE cheque_payment SET status = 'Paid' WHERE status = 'Open'";
        jdbcTemplate.update(updateQuery);
    }

    @Bean
    public Step updateChequePaymentStatusStep() {
        return stepBuilderFactory.get("updateChequePaymentStatusStep")
                .tasklet((contribution, chunkContext) -> {
                    updateChequePaymentStatus();
                    return null;
                })
                .allowStartIfComplete(true)
                .build();
    }

    @Bean
    public FlatFileItemReader<ChequePaymentDto> chequePaymentReader() {
        ChequePaymentDto dto = new ChequePaymentDto();

        return new FlatFileItemReaderBuilder<ChequePaymentDto>()
                .name("customerReader")
                .resource(new FileSystemResource("src/main/resources/ClearingFile.csv"))
                .linesToSkip(1)
                .lineMapper(lineMapper())
                .build();
    }

    private LineMapper<ChequePaymentDto> lineMapper() {
        DefaultLineMapper<ChequePaymentDto> lineMapper = new DefaultLineMapper<>();
        DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();
        lineTokenizer.setDelimiter(",");
        lineTokenizer.setStrict(false);
        lineTokenizer.setNames("FBO AccountNumber","VENDOR AccountNumber","FBO RoutingNumber","Vendor RoutingNumber","Amount","VendorBankName","PaymentRefId");
        BeanWrapperFieldSetMapper<ChequePaymentDto> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(ChequePaymentDto.class);
        lineMapper.setLineTokenizer(lineTokenizer);
        lineMapper.setFieldSetMapper(fieldSetMapper);

        return lineMapper;
    }

    public ChequePaymentProcessor processor() {
        return new ChequePaymentProcessor();
    }

    @Bean
    public ItemWriter<ChequePaymentDto> customerWriter() {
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
    public ItemWriter<ChequePaymentDto> customerCompositeWriter() {
        return items -> {
            for (ChequePaymentDto item : items) {
                PaymentStatusDto paymentStatusdto = new PaymentStatusDto();
                paymentStatusdto.setId(item.getPaymentRefId());
                paymentStatusdto.setStatus("PAID");
                hitExternalApi(paymentStatusdto);
            }
        };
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
                .<ChequePaymentDto, ChequePaymentDto>chunk(10)
                .reader(chequePaymentReader())
                .writer(customerCompositeWriter())
                .writer(customerWriter())
                .allowStartIfComplete(true)
                .build();
    }

    @Bean
    public Step dbToCsvStep() {
        return stepBuilderFactory.get("dbToCsvStep")
                .<ChequePaymentDto, ChequePaymentDto>chunk(10)
                .reader(chequePaymentReader())
                .processor(processor())
                .writer(customerCompositeWriter())
                .allowStartIfComplete(true)
                .build();
    }


    @Bean
    public Job achPaymentJob() {
        return jobBuilderFactory.get("achPaymentJob")
                .incrementer(new RunIdIncrementer())
                .start(dbToCsvStep())
                .next(hitExternalApiStep())
                .next(updateChequePaymentStatusStep())
                .build();
    }
}
