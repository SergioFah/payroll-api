package com.sergiofah.payroll.batch;

import com.sergiofah.payroll.repository.EmployeeRubricRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class PayrollJobConfig {

    @Bean
    public Job csvPayrollJob(JobRepository jobRepository, Step csvStep) {
        return new JobBuilder("csvPayrollJob", jobRepository)
                .start(csvStep)
                .build();
    }
}
