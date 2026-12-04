package com.nagarro.config;


import com.nagarro.dto.ChequePaymentDto;
import com.nagarro.dto.PaymentStatusDto;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.transform.DelimitedLineAggregator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import javax.sql.DataSource;
import java.io.Writer;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;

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
        String updateQuery = "UPDATE cheque_payment SET status = 'Open' WHERE status = 'Created'";
        jdbcTemplate.update(updateQuery);
    }

    @Bean
    public Step updateChequePaymentStatusStep() {
        return stepBuilderFactory.get("updateACHPaymentStatusStep")
                .tasklet((contribution, chunkContext) -> {
                    updateChequePaymentStatus();
                    return null;
                })
                .allowStartIfComplete(true)
                .build();
    }

    @Bean
    public JdbcCursorItemReader<ChequePaymentDto> achPaymentReader() {
        JdbcCursorItemReader<ChequePaymentDto> reader = new JdbcCursorItemReader<>();
        reader.setDataSource(dataSource);
        reader.setSql("SELECT ap.id, ap.fbo_account_id, ap.vendor_account_id, ap.amount,ap.payment_ref_id," +
                "a1.account_number AS fboAccountNumber, " +
                "a2.account_number AS vendorAccountNumber, " +
                "a1.routing_number AS fboRoutingNumber, " +
                "a2.routing_number AS vendorRoutingNumber ," +
                "a2.bank_name AS vendorBankName " +
                "FROM cheque_payment ap " +
                "JOIN bank_accounts a1 ON ap.fbo_account_id = a1.id " +
                "JOIN bank_accounts a2 ON ap.vendor_account_id = a2.id " +
                "WHERE ap.status = 'Created'");
//        reader.setRowMapper(new PaymentRowMapper());
        reader.setRowMapper((ResultSet rs, int rowNum) -> {
            ChequePaymentDto dto = new ChequePaymentDto();
            dto.setFboAccountNumber(rs.getString("fboAccountNumber"));
            dto.setVendorAccountNumber(rs.getString("vendorAccountNumber"));
            dto.setFboRoutingNumber(rs.getString("fboRoutingNumber"));
            dto.setVendorRoutingNumber(rs.getString("vendorRoutingNumber"));
            dto.setAmount(rs.getDouble("amount"));
            dto.setId(rs.getInt("id"));
            dto.setPaymentRefId(rs.getInt("payment_ref_id"));
            dto.setVendorBankName(rs.getString("vendorBankName"));

            return dto;
        });

        return reader;
    }

    public ChequePaymentProcessor processor() {
        return new ChequePaymentProcessor();
    }

    @Bean
    public FlatFileItemWriter<ChequePaymentDto> achPaymentWriter() {
        FlatFileItemWriter<ChequePaymentDto> writer = new FlatFileItemWriter<>();
        writer.setResource(getUniqueCsvResource());
        writer.setAppendAllowed(true);
        writer.setShouldDeleteIfEmpty(true);
        writer.setShouldDeleteIfExists(true);

        writer.setHeaderCallback((Writer writerr) -> {
            writerr.write("FBOAccountNumber,VENDORAccountNumber,FBORoutingNumber,VendorRoutingNumber,Amount,VendorBankName,PaymentRefId");
        });
        writer.setLineAggregator(new DelimitedLineAggregator<ChequePaymentDto>() {{
            setDelimiter(",");
            setFieldExtractor(dto -> new String[]{
                    String.valueOf(dto.getFboAccountNumber()),
                    String.valueOf(dto.getVendorAccountNumber()),
                    String.valueOf(dto.getFboRoutingNumber()),
                    String.valueOf(dto.getVendorRoutingNumber()),
                    String.valueOf(dto.getAmount()),
                    String.valueOf(dto.getVendorBankName()),
                    String.valueOf(dto.getPaymentRefId()),

            });
        }});
        return writer;
    }

    private FileSystemResource getUniqueCsvResource() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String fileName = "XYZBank" + dateFormat.format(new Date()) + ".csv";
        return new FileSystemResource("src/main/resources/" + fileName);
    }

    @Bean
    public ItemWriter<ChequePaymentDto> customerCompositeWriter() {
        return items -> {
            for (ChequePaymentDto item : items) {
                PaymentStatusDto paymentStatusdto = new PaymentStatusDto();
                paymentStatusdto.setId(item.getPaymentRefId());
                paymentStatusdto.setStatus("ISSUED");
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
                .reader(achPaymentReader())
                .writer(customerCompositeWriter())
                .allowStartIfComplete(true)
                .build();
    }

    @Bean
    public Step dbToCsvStep() {
        return stepBuilderFactory.get("dbToCsvStep")
                .<ChequePaymentDto, ChequePaymentDto>chunk(10)
                .reader(achPaymentReader())
                .processor(processor())
                .writer(achPaymentWriter())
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
