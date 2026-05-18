package com.example.demo.controller;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/batch")
public class BatchController {

    private final JobLauncher jobLauncher;
    private final Job productJob;

    public BatchController(JobLauncher jobLauncher, Job productJob) {
        this.jobLauncher = jobLauncher;
        this.productJob = productJob;
    }

    @PostMapping("/products")
    public Map<String, Object> runProductBatch() throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addLong("runTime", System.currentTimeMillis())
                .toJobParameters();

        JobExecution execution = jobLauncher.run(productJob, params);

        return Map.of(
                "message", "Batch job started/completed. Check console for chunk processing logs.",
                "jobStatus", execution.getStatus().toString(),
                "jobId", execution.getJobId()
        );
    }
}
