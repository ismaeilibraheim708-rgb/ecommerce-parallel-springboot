package com.example.demo.config;

import com.example.demo.entity.Product;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.batch.core.repository.JobRepository;

@Configuration
@EnableBatchProcessing
public class BatchConfig {

    @Bean
    public JpaPagingItemReader<Product> reader(EntityManagerFactory emf) {

        JpaPagingItemReader<Product> reader = new JpaPagingItemReader<>();
        reader.setEntityManagerFactory(emf);
        reader.setQueryString("SELECT p FROM Product p");
        reader.setPageSize(5);

        return reader;
    }

    @Bean
    public Step step(JobRepository jobRepository,
                     PlatformTransactionManager tx,
                     JpaPagingItemReader<Product> reader) {

        return new StepBuilder("step", jobRepository)
                .<Product, Product>chunk(5, tx)
                .reader(reader)
                .writer(items -> {
                    System.out.println("Processing chunk:");
                    items.forEach(p -> System.out.println(p.getName()));
                })
                .build();
    }

    @Bean
    public Job job(JobRepository jobRepository, Step step) {

        return new JobBuilder("productJob", jobRepository)
                .start(step)
                .build();
    }
}