package com.sergiofah.payroll.controller;

import com.sergiofah.payroll.entity.PayrollSheet;
import com.sergiofah.payroll.repository.PayrollSheetRepository;
import com.sergiofah.payroll.service.PayrollJobService;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/processamentos")
public class JobController {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private final PayrollJobService payrollJobService;

    @Autowired
    private JobExplorer jobExplorer;

    @Autowired
    private PayrollSheetRepository payrollSheetRepository;

    public JobController(PayrollJobService payrollJobService) {
        this.payrollJobService = payrollJobService;
    }

    @PostMapping("/relatorios")
    public ResponseEntity<String> processPayroll(@RequestParam("competenciaMes") Integer month,
                                                 @RequestParam("competenciaAno") Integer year,
                                                 @RequestParam("formato") String format) throws Exception {
        return payrollJobService.startPayrollJob(month,year,format);
    }

    @GetMapping("/{executionId}/status")
    public ResponseEntity<String> getExecutionStatus(@PathVariable Long executionId) {
        JobExecution execution = jobExplorer.getJobExecution(executionId);
        if (execution == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok("Status do Job de ID:" + executionId + ": " + execution.getStatus());
    }

    @GetMapping("/relatorios/{executionId}")
    public ResponseEntity<?> getPayroll(@PathVariable Long executionId) {
        JobExecution execution = jobExplorer.getJobExecution(executionId);
        if (execution == null) {
            return ResponseEntity.notFound().build();
        }

        if (!execution.getStatus().isUnsuccessful() && execution.getStatus().isRunning()) {
            return ResponseEntity.ok("Relatório ainda em processamento...");
        }

        List<PayrollSheet> sheets = payrollSheetRepository.findAllByExecutionId(executionId);

        if (sheets.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhuma folha encontrada para esse ID: " + executionId);
        }

        return ResponseEntity.ok(sheets);
    }
}