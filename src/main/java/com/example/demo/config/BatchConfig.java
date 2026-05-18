package com.example.demo.config;

import com.example.demo.entity.Product;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {

    @Bean
    public JpaPagingItemReader<Product> productReader(EntityManagerFactory entityManagerFactory) {
        JpaPagingItemReader<Product> reader = new JpaPagingItemReader<>();
        reader.setName("productReader");
        reader.setEntityManagerFactory(entityManagerFactory);
        reader.setQueryString("SELECT p FROM Product p ORDER BY p.id");
        reader.setPageSize(5);
        return reader;
    }

    @Bean
    public ItemWriter<Product> productWriter() {
        return new ItemWriter<Product>() {
            @Override
            public void write(Chunk<? extends Product> chunk) {
                System.out.println("[BATCH] Processing Chunk Size: " + chunk.size());
                for (Product product : chunk) {
                    System.out.println("[BATCH] Product: " + product.getName()
                            + " | Stock: " + product.getStock()
                            + " | Price: " + product.getPrice());
                }
            }
        };
    }

    @Bean
    public Step productStep(JobRepository jobRepository,
                            PlatformTransactionManager transactionManager,
                            JpaPagingItemReader<Product> productReader,
                            ItemWriter<Product> productWriter) {
        return new StepBuilder("product-step", jobRepository)
                .<Product, Product>chunk(5, transactionManager)
                .reader(productReader)
                .writer(productWriter)
                .build();
    }

    @Bean
    public Job productJob(JobRepository jobRepository, Step productStep) {
        return new JobBuilder("product-job", jobRepository)
                .start(productStep)
                .build();
    }
}
