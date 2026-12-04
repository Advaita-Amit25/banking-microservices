package com.nagarro.springbatch.config;

import com.nagarro.springbatch.domain.Food;
import com.nagarro.springbatch.repository.FoodRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.item.json.JacksonJsonObjectMarshaller;
import org.springframework.batch.item.json.JsonFileItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;

@Configuration
@EnableBatchProcessing
public class CsvBatchConfig {
    @Autowired
    private FoodRepository foodRepository;
    @Autowired
    private StepBuilderFactory stepBuilderFactory;
    @Autowired
    private JobBuilderFactory jobBuilderFactory;

    //    Create Reader
    @Bean
    public FlatFileItemReader<Food> foodReader() {
        FlatFileItemReader<Food> itemReader = new FlatFileItemReader<>();
        itemReader.setResource(new ClassPathResource("foods.csv"));
        itemReader.setName("csv-file-reader");
        itemReader.setLinesToSkip(1);
        itemReader.setLineMapper(lineMapper());
        return itemReader;
    }

    private LineMapper<Food> lineMapper() {
        DefaultLineMapper<Food> lineMapper = new DefaultLineMapper<>();
        DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();
        lineTokenizer.setDelimiter(",");
        lineTokenizer.setStrict(false);
        lineTokenizer.setNames("FirstName", "Gender", "City", "Frequency", "Item", "Spend");

        BeanWrapperFieldSetMapper<Food> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(Food.class);

        lineMapper.setLineTokenizer(lineTokenizer);
        lineMapper.setFieldSetMapper(fieldSetMapper);

        return lineMapper;
    }

    //    Create Processor
    @Bean
    public FoodProcessor foodProcessor() {
        return new FoodProcessor();
    }

    //    Create Writer
//    @Bean
//    public RepositoryItemWriter<Food> foodItemWriter() {
//        RepositoryItemWriter<Food> repositoryItemWriter = new RepositoryItemWriter<>();
//        repositoryItemWriter.setRepository(foodRepository);
//        repositoryItemWriter.setMethodName("save");
//        return repositoryItemWriter;
//    }
    @Bean
    public JsonFileItemWriter<Food> jsonFileItemWriter() {
        JacksonJsonObjectMarshaller<Food> marshaller = new JacksonJsonObjectMarshaller<>();
        JsonFileItemWriter<Food> writer = new JsonFileItemWriter<>(new ClassPathResource("output.json"), marshaller);
        writer.setAppendAllowed(true); // Set to true if you want to append to an existing file
        return writer;
    }

    //    Create Step
//    @Bean
//    public Step step1() {
//        return stepBuilderFactory.get("step1").
//                <Food, Food>chunk(10)
//                .reader(foodReader())
//                .processor(foodProcessor())
//                .writer(foodItemWriter())
//                .build();
//    }
    @Bean
    public Step step2() {
        return stepBuilderFactory.get("step2").<Food,Food>chunk(10)
                .reader(foodReader())
                .processor(foodProcessor())
                .writer(jsonFileItemWriter())
                .build();
    }
// We can have Multiple Steps and all these steps can be excecuted in Job Builder Factory;


    //    Create Job
    @Bean
    public Job job() {
        return jobBuilderFactory.get("Food-Job")
                .start(step2())
                .build();
    }
}
