package com.sergiofah.payroll.controller;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job csvPayrollJob;

    @PostMapping("/run-payroll")
    public String runPayrollJob(@RequestParam("month") Integer month,
                                @RequestParam("year") Integer year) throws Exception {
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .addString("month", String.valueOf(month))
                .addString("year", String.valueOf(year))
                .toJobParameters();

        jobLauncher.run(csvPayrollJob, jobParameters);
        return "Job iniciado: csvPayrollJob com month=" + month + ", year=" + year;
    }
}