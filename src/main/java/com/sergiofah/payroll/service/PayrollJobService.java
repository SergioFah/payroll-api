package com.sergiofah.payroll.service;

import com.sergiofah.payroll.entity.PayrollSheet;
import com.sergiofah.payroll.repository.PayrollSheetRepository;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class PayrollJobService {

    private final JobLauncher jobLauncher;
    private final JobExplorer jobExplorer;
    private final Job csvPayrollJob;
    private final Job dbPayrollJob;
    private PayrollSheetRepository payrollSheetRepository;

    public PayrollJobService(JobLauncher jobLauncher,
                             JobExplorer jobExplorer,
                             Job csvPayrollJob,
                             Job dbPayrollJob,
                             PayrollSheetRepository payrollSheetRepository) {
        this.jobLauncher = jobLauncher;
        this.jobExplorer = jobExplorer;
        this.csvPayrollJob = csvPayrollJob;
        this.dbPayrollJob = dbPayrollJob;
        this.payrollSheetRepository = payrollSheetRepository;
    }

    public ResponseEntity<String> startPayrollJob(Integer month, Integer year, String format) throws Exception {
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("month", String.valueOf(month))
                .addString("year", String.valueOf(year))
                .toJobParameters();

        Job job;
        if ("CSV".equalsIgnoreCase(format)) {
            job = csvPayrollJob;
        } else if ("TABLE".equalsIgnoreCase(format)) {
            job = dbPayrollJob;
        } else {
            return ResponseEntity.badRequest().body("Formato inválido: " + format);
        }

        try {
            JobExecution execution = jobLauncher.run(job, jobParameters);
            return ResponseEntity.ok("Job iniciado com ID: " + execution.getId());
        } catch (JobInstanceAlreadyCompleteException e) {
            JobInstance instance = jobExplorer.getJobInstance(job.getName(), jobParameters);
            if (instance != null) {
                List<JobExecution> executions = jobExplorer.getJobExecutions(instance);
                JobExecution lastExecution = executions.stream()
                        .max(Comparator.comparing(JobExecution::getCreateTime))
                        .orElse(null);

                if (lastExecution != null) {
                    return ResponseEntity.ok(
                            "Job já executado anteriormente com ID: " + lastExecution.getId()
                    );
                }
            }
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Job já foi executado com esses parâmetros.");
        }
    }

    public ResponseEntity<?> findPayrollJob(Long executionId) {
        List<PayrollSheet> sheets = payrollSheetRepository.findAllByExecutionId(executionId);

        if (sheets.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhuma folha encontrada para esse ID: " + executionId);
        }

        return ResponseEntity.ok(sheets);
    }
}
