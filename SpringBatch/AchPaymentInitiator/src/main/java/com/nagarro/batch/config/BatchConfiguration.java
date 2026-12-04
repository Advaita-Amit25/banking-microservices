package com.nagarro.batch.config;


import com.nagarro.batch.dto.ACHPaymentDto;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.transform.DelimitedLineAggregator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;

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

    public void updateACHPaymentStatus() {
//        TODO
        String updateQuery = "UPDATE ach_payments SET status = 'Sent' WHERE status = 'Created'";
        jdbcTemplate.update(updateQuery);
    }


    @Bean
    public JdbcCursorItemReader<ACHPaymentDto> achPaymentReader() {
        JdbcCursorItemReader<ACHPaymentDto> reader = new JdbcCursorItemReader<>();
        reader.setDataSource(dataSource);
        reader.setSql("SELECT ap.id, ap.from_account_id, ap.to_account_id, ap.amount,ap.payment_ref_id, " +
                "a1.account_number AS fromAccountNumber, " +
                "a2.account_number AS toAccountNumber, " +
                "a1.routing_number AS fromRoutingNumber, " +
                "a2.routing_number AS toRoutingNumber " +
                "FROM ach_payments ap " +
                "JOIN bank_accounts a1 ON ap.from_account_id = a1.id " +
                "JOIN bank_accounts a2 ON ap.to_account_id = a2.id " +
                "WHERE ap.status = 'Created'");
        reader.setRowMapper(new PaymentRowMapper());
        return reader;
    }

    public ACHPaymentProcessor processor() {
        return new ACHPaymentProcessor();
    }

    @Bean
    public FlatFileItemWriter<ACHPaymentDto> achPaymentWriter() {
        FlatFileItemWriter<ACHPaymentDto> writer = new FlatFileItemWriter<>();
        writer.setResource(getUniqueCsvResource());
        writer.setAppendAllowed(true);
        writer.setShouldDeleteIfEmpty(true);
        writer.setShouldDeleteIfExists(true);

        writer.setHeaderCallback((Writer writerr) -> {
            writerr.write("Source AccountNumber,Destination AccountNumber,Source RoutingNumber,Destination RoutingNumber,Amount,ReferenceId,PaymentRefId");
        });
        writer.setLineAggregator(new DelimitedLineAggregator<ACHPaymentDto>() {{
            setDelimiter(",");
            setFieldExtractor(dto -> new String[]{
                    String.valueOf(dto.getFromAccountNumber()),
                    String.valueOf(dto.getToAccountNumber()),
                    String.valueOf(dto.getFromRoutingNumber()),
                    String.valueOf(dto.getToRoutingNumber()),
                    String.valueOf(dto.getAmount()),
                    String.valueOf(dto.getId()),
                    String.valueOf(dto.getPaymentRefId())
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
    public Step dbToCsvStep() {
        return stepBuilderFactory.get("dbToCsvStep")
                .<ACHPaymentDto, ACHPaymentDto>chunk(10)
                .reader(achPaymentReader())
                .processor(processor())
                .writer(achPaymentWriter())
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
    public Job achPaymentJob() {
        return jobBuilderFactory.get("achPaymentJob")
                .incrementer(new RunIdIncrementer())
                .flow(dbToCsvStep())
                .next(updateACHPaymentStatusStep())
                .end()
                .build();
    }
}
