package com.gehc.spring_batch.config;

import com.gehc.spring_batch.batch.CustomerProcessor;
import com.gehc.spring_batch.dto.Customer;
import com.gehc.spring_batch.exceptions.ExceptionStepPolicy;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.batch.infrastructure.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileItemWriter;
import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.infrastructure.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.infrastructure.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineAggregator;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration//create obj during runtime managed by IOC
@EnableJdbcJobRepository // enable jdbc for storing job status
@EnableBatchProcessing // to process job
public class CustomerBatchConfig {

    @Bean
    public Job importJob(JobRepository jobRepository, Step step) {
        return new JobBuilder("importJob", jobRepository)//JobBuilder --> Used to create Job objects and jobRepository --> Stores job execution metadata.Spring Batch automatically creates tables: BATCH_JOB_INSTANCE BATCH_JOB_EXECUTION BATCH_STEP_EXECUTION
                .start(step)
                .build();
    }

    @Bean
    public Step step(JobRepository jobRepository,
                     PlatformTransactionManager transactionManager,//Controls database transactions. [Example:Chunksize = 2
                     FlatFileItemReader<Customer> reader,//FlatFileItemReader --> Reads data from flat files.here CSV/
                     CustomerProcessor processor,
                     JdbcBatchItemWriter<Customer> writer) {

        return new StepBuilder("importCsvStep", jobRepository)
                .<Customer, Customer>chunk(100, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skipLimit(100)
                .skipPolicy(skipPolicy())
                .build();
    }

    @Bean
    public FlatFileItemReader<Customer> reader() {
        DefaultLineMapper<Customer> mapper = new DefaultLineMapper<>();
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setNames("id", "name", "email", "city", "age");
        tokenizer.setDelimiter(",");
        tokenizer.setStrict(true);
        BeanWrapperFieldSetMapper<Customer> fieldMapper = new BeanWrapperFieldSetMapper<>();
        fieldMapper.setTargetType(Customer.class);
        mapper.setLineTokenizer(tokenizer);
        mapper.setFieldSetMapper(fieldMapper);
        FlatFileItemReader<Customer> reader =
                new FlatFileItemReader<>(new ClassPathResource("input/customers.csv"), mapper);
        reader.setLinesToSkip(1);//skip header
        return reader;
    }


    @Bean
    public JdbcBatchItemWriter<Customer> writer(DataSource dataSource) {
        JdbcBatchItemWriter<Customer> writer = new JdbcBatchItemWriter<>();
        writer.setSql("INSERT INTO customer(id,name,email,city,age) VALUES(:id,:name,:email,:city,:age)");
        writer.setItemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>());
        writer.setDataSource(dataSource);
        writer.afterPropertiesSet();
        return writer;
    }
// db to csv file
//    @Bean
//    public FlatFileItemWriter<Customer> exportWriter() {
//
//        BeanWrapperFieldExtractor<Customer> extractor = new BeanWrapperFieldExtractor<>();
//        extractor.setNames(new String[]{"id","name","email","city"});
//        DelimitedLineAggregator<Customer> aggregator = new DelimitedLineAggregator<>();
//        aggregator.setFieldExtractor(extractor);
//
//        FlatFileItemWriter<Customer> writer =
//                new FlatFileItemWriter<>(
//                        new FileSystemResource("output/customers_export.csv"),
//                        aggregator
//                );
//
//        return writer;
//    }

    @Bean
    public SkipPolicy skipPolicy() {
        return new ExceptionStepPolicy();
    }
}
