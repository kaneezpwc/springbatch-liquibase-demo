package com.gehc.spring_batch.config;

import com.gehc.spring_batch.batch.ProductProcessor;
import com.gehc.spring_batch.dto.Product;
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
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@EnableJdbcJobRepository
@EnableBatchProcessing
public class ProductBactchConfig {
    @Bean
    public FlatFileItemReader<Product> productReader() {//FlatFileItemReader --> Reads data from flat files.here CSV/
        return new FlatFileItemReaderBuilder<Product>()//FlatFileItemReaderBuilder-->Helps build the reader easily.
                // Instead of writing many setters.
                .name("personItemReader")
                .resource(new ClassPathResource("input/product.csv"))
                .linesToSkip(1)//skip header
                .targetType(Product.class)//Spring converts CSV rows into Customer objects.
                .delimited()//CSV format with Comma separated values
                .names("id", "name", "price")
                .build();
    }


    @Bean
    public JdbcBatchItemWriter<Product> productWriter(DataSource dataSource) {
        JdbcBatchItemWriter<Product> writer = new JdbcBatchItemWriter<>();
        writer.setSql("INSERT INTO product(id,name,price) VALUES(:id,:name,:price)");
        writer.setItemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>());
        writer.setDataSource(dataSource);
        writer.afterPropertiesSet();
        return writer;
    }


    @Bean
    public Job productJob(JobRepository jobRepository,
                          @Qualifier("productStep") Step productStep) {

        return new JobBuilder("productJob", jobRepository)
                .start(productStep)
                .build();
    }

    @Bean
    public Step productStep(JobRepository jobRepository,
                            PlatformTransactionManager transactionManager,
                            FlatFileItemReader<Product> reader,
                            ProductProcessor processor,
                            JdbcBatchItemWriter<Product> writer) {

        return new StepBuilder("productCsvStep", jobRepository)
                .<Product, Product>chunk(100, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skipLimit(100)
                .skipPolicy(productSkipPolicy())
                .build();
    }

    @Bean
    public SkipPolicy productSkipPolicy() {
        return new ExceptionStepPolicy();
    }
}
