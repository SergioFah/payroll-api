package com.sergiofah.payroll.batch;

import com.sergiofah.payroll.entity.EmployeeRubric;
import com.sergiofah.payroll.model.PayrollConsolidated;
import com.sergiofah.payroll.repository.EmployeeRepository;
import com.sergiofah.payroll.repository.EmployeeRubricRepository;
import com.sergiofah.payroll.repository.PayrollSheetRepository;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.data.RepositoryItemReader;
import org.springframework.batch.item.data.builder.RepositoryItemReaderBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.PlatformTransactionManager;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class PayrollStepConfig {

    @Autowired
    private EmployeeRubricRepository employeeRubricRepository;

    @Value("${output.file.path}")
    private String outputFilePath;

    private final Map<String, PayrollConsolidated> globalConsolidated = new HashMap<>();
    @Bean
    @StepScope
    public RepositoryItemReader<EmployeeRubric> employeeRubricItemReader() {

        RepositoryItemReader items = new RepositoryItemReaderBuilder<EmployeeRubric>()
                .name("employeeRubricItemReader")
                .repository(employeeRubricRepository)
                .methodName("findAll")
                .pageSize(10)
                .sorts(Map.of("employee.id", Sort.Direction.ASC))
                .build();

        return items;
    }


    @Bean
    @StepScope
    public ItemProcessor<EmployeeRubric, EmployeeRubric> employeeRubricItemProcessor(
            @Value("#{jobParameters['month']}") Integer month,
            @Value("#{jobParameters['year']}") Integer year) {

        return item -> {
            if (item.getMonth().equals(month) && item.getYear().equals(year)) {
                return item;
            }
            return null;
        };
    }


    @Bean
    public ItemWriter<EmployeeRubric> consolidatedWriter() {
        return items -> {
            for (EmployeeRubric item : items) {
                String key = item.getEmployee().getRegistration()
                        + "_" + item.getMonth()
                        + "_" + item.getYear();

                PayrollConsolidated c = globalConsolidated.computeIfAbsent(key, k -> {
                    PayrollConsolidated pc = new PayrollConsolidated();
                    pc.setRegistration(item.getEmployee().getRegistration());
                    pc.setMonth(item.getMonth());
                    pc.setYear(item.getYear());
                    pc.setTotalAdvantages(BigDecimal.ZERO);
                    pc.setTotalDiscounts(BigDecimal.ZERO);
                    pc.setDetails("{}");
                    return pc;
                });

                if ("V".equals(item.getRubric().getType())) {
                    c.setTotalAdvantages(c.getTotalAdvantages().add(item.getAmount()));
                } else if ("D".equals(item.getRubric().getType())) {
                    c.setTotalDiscounts(c.getTotalDiscounts().add(item.getAmount()));
                }

                String detalhes = c.getDetails().replace("}", "");
                if (detalhes.equals("{")) {
                    detalhes += item.getRubric().getCode() + ": " + item.getAmount() + "}";
                } else {
                    detalhes += ", " + item.getRubric().getCode() + ": " + item.getAmount() + "}";
                }
                c.setDetails(detalhes);
            }
        };
    }

    @Bean
    public Step csvStep(JobRepository jobRepository,
                        PlatformTransactionManager transactionManager,
                        ItemProcessor<EmployeeRubric, EmployeeRubric> employeeRubricItemProcessor,
                        RepositoryItemReader<EmployeeRubric> employeeRubricItemReader,
                        ItemWriter<EmployeeRubric> consolidatedWriter) {

        return new StepBuilder("csvStep", jobRepository)
                .<EmployeeRubric, EmployeeRubric>chunk(10, transactionManager)
                .reader(employeeRubricItemReader)
                .processor(employeeRubricItemProcessor)
                .writer(consolidatedWriter)
                .listener(new CsvStepListener(globalConsolidated, outputFilePath))
                .build();
    }

    @Bean
    public Step dbStep(JobRepository jobRepository,
                        PlatformTransactionManager transactionManager,
                        ItemProcessor<EmployeeRubric, EmployeeRubric> employeeRubricItemProcessor,
                        RepositoryItemReader<EmployeeRubric> employeeRubricItemReader,
                        ItemWriter<EmployeeRubric> consolidatedWriter,
                        PayrollSheetRepository payrollSheetRepository,
                        EmployeeRepository employeeRepository) {

        return new StepBuilder("dbStep", jobRepository)
                .<EmployeeRubric, EmployeeRubric>chunk(10, transactionManager)
                .reader(employeeRubricItemReader)
                .processor(employeeRubricItemProcessor)
                .writer(consolidatedWriter)
                .listener(new DbStepListener(globalConsolidated, payrollSheetRepository, employeeRepository))
                .build();
    }
}
