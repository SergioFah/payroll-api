package com.sergiofah.payroll.batch;

import com.sergiofah.payroll.model.EmployeeRubric;
import com.sergiofah.payroll.model.PayrollSheet;
import com.sergiofah.payroll.repository.EmployeeRubricRepository;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.data.RepositoryItemReader;
import org.springframework.batch.item.data.builder.RepositoryItemReaderBuilder;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.item.file.transform.DelimitedLineAggregator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class PayrollStepConfig {

    @Autowired
    private EmployeeRubricRepository employeeRubricRepository;

    @Value("${output.file.path:employee_rubrics.csv}")
    private String outputFilePath;

    @Bean
    @StepScope
    public RepositoryItemReader<EmployeeRubric> employeeRubricItemReader(
            @Value("#{jobParameters['month']}") Integer month,
            @Value("#{jobParameters['year']}") Integer year) {

        RepositoryItemReader items = new RepositoryItemReaderBuilder<EmployeeRubric>()
                .name("employeeRubricItemReader")
                .repository(employeeRubricRepository)
                .methodName("findByMonthAndYear")
                .arguments(month, year)
                .pageSize(10)
                .sorts(Map.of("employee.id", Sort.Direction.ASC))
                .build();

        return items;
    }


    //TODO LÓGICA PARA AGREGAR OS VALORES NOS LOGS
//    @Bean
//    @StepScope
//    public ItemProcessor<EmployeeRubric, PayrollSheet> employeeRubricItemProcessor(
//            @Value("#{jobParameters['month']}") Integer month,
//            @Value("#{jobParameters['year']}") Integer year,
//            @Value("#{jobExecution.executionId}") Long executionId) {
//
//        Map<Long, PayrollSheet> accumulator = new HashMap<>();
//
//        return employeeRubric -> {
//            Long employeeId = employeeRubric.getEmployee().getId();
//
//            PayrollSheet sheet = accumulator.computeIfAbsent(
//                    employeeId,
//                    id -> new PayrollSheet(
//                            employeeRubric.getEmployee(),
//                            year,
//                            month,
//                            executionId
//                    )
//            );
//
//            if ("V".equals(employeeRubric.getRubric().getType())) {
//                sheet.addCredit(employeeRubric.getAmount());
//            } else if ("D".equals(employeeRubric.getRubric().getType())) {
//                sheet.addDebit(employeeRubric.getAmount());
//            }
//
//            return sheet;
//        };
//    }


    @Bean
    public ItemWriter<EmployeeRubric> employeeRubricWriter() {
        return items -> {
            for (EmployeeRubric item : items) {
                System.out.println(item);
            }
        };
    }

    @Bean
    public Step csvStep(JobRepository jobRepository,
                        PlatformTransactionManager transactionManager,
                        RepositoryItemReader<EmployeeRubric> employeeRubricItemReader,
                        ItemWriter<EmployeeRubric> employeeRubricWriter) {

        return new StepBuilder("csvStep", jobRepository)
                .<EmployeeRubric, EmployeeRubric>chunk(10, transactionManager)
                .reader(employeeRubricItemReader)
                .writer(employeeRubricWriter)
                .build();
    }
}
