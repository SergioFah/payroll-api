package com.sergiofah.payroll.batch;

import com.sergiofah.payroll.entity.Employee;
import com.sergiofah.payroll.entity.PayrollSheet;
import com.sergiofah.payroll.model.PayrollConsolidated;
import com.sergiofah.payroll.repository.EmployeeRepository;
import com.sergiofah.payroll.repository.PayrollSheetRepository;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;

import java.math.BigDecimal;
import java.util.Map;

public class DbStepListener implements StepExecutionListener {

    private final Map<String, PayrollConsolidated> globalConsolidated;
    private final PayrollSheetRepository payrollSheetRepository;
    private final EmployeeRepository employeeRepository;

    public DbStepListener(Map<String, PayrollConsolidated> globalConsolidated,
                                PayrollSheetRepository payrollSheetRepository,
                                EmployeeRepository employeeRepository) {
        this.globalConsolidated = globalConsolidated;
        this.payrollSheetRepository = payrollSheetRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public void beforeStep(StepExecution stepExecution) {
        globalConsolidated.clear();
        System.out.println("Iniciando persistência no banco...");
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        try {
            Long executionId = stepExecution.getJobExecution().getId();

            for (PayrollConsolidated c : globalConsolidated.values()) {
                Employee employee = employeeRepository.findByRegistration(c.getRegistration())
                        .orElseThrow(() -> new RuntimeException("Funcionário não encontrado: " + c.getRegistration()));

                BigDecimal netValue = c.getTotalAdvantages().subtract(c.getTotalDiscounts());

                PayrollSheet sheet = new PayrollSheet(
                        null,
                        executionId,
                        employee,
                        c.getYear(),
                        c.getMonth(),
                        c.getTotalAdvantages(),
                        c.getTotalDiscounts(),
                        netValue,
                        c.getDetails()
                );

                payrollSheetRepository.save(sheet);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Persistência falhou...");
            return ExitStatus.FAILED;
        }

        System.out.println("Persistência concluída com sucesso!");
        return ExitStatus.COMPLETED;
    }
}
