package com.sergiofah.payroll.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PayrollJobConfig {

    @Bean
    public Job csvPayrollJob(JobRepository jobRepository, Step csvStep) {
        return new JobBuilder("csvPayrollJob", jobRepository)
                .start(csvStep)
                .build();
    }

    @Bean
    public Job dbPayrollJob(JobRepository jobRepository, Step dbStep) {
        return new JobBuilder("dbPayrollJob", jobRepository)
                .start(dbStep)
                .build();
    }
}
