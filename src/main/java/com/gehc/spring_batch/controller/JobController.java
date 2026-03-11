package com.gehc.spring_batch.controller;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class JobController {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job importJob;
    @Autowired
    private Job productJob;

    @GetMapping("/run-import")
    public String customer() throws Exception {

        JobExecution execution =
                jobLauncher.run(importJob,
                        new JobParametersBuilder()
                                .addLong("time", System.currentTimeMillis())
                                .toJobParameters());

        return execution.getStatus().toString();
    }

    @GetMapping("/prodcut-import")
    public String prodcut() throws Exception {

        JobExecution execution =
                jobLauncher.run(productJob,
                        new JobParametersBuilder()
                                .addLong("time", System.currentTimeMillis())
                                .toJobParameters());

        return execution.getStatus().toString();
    }
}
