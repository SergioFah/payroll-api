package com.sergiofah.payroll.batch;

import com.sergiofah.payroll.model.PayrollConsolidated;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Random;

public class CsvStepListener implements StepExecutionListener {

    private final Map<String, PayrollConsolidated> globalConsolidated;

    private String outputFilePath;

    public CsvStepListener(Map<String, PayrollConsolidated> globalConsolidated,String outputFilePath) {
        this.globalConsolidated = globalConsolidated;
        this.outputFilePath = outputFilePath;
    }

    @Override
    public void beforeStep(StepExecution stepExecution) {
        globalConsolidated.clear();
        System.out.println("Iniciando salvamento do arquivo .csv...");
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {

        String path = outputFilePath + new Random().nextInt(900) + ".csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("Matrícula,Mês,Ano,Total de vantagens,Total de descontos,Total líquido,Detalhes");

            for (PayrollConsolidated c : globalConsolidated.values()) {
                BigDecimal totalLiquido = c.getTotalAdvantages().subtract(c.getTotalDiscounts());

                pw.printf("%s,%d,%d,%s,%s,%s,%s%n",
                        c.getRegistration(),
                        c.getMonth(),
                        c.getYear(),
                        c.getTotalAdvantages(),
                        c.getTotalDiscounts(),
                        totalLiquido,
                        "\"" + c.getDetails() + "\"");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("O salvamento falhou...");
            return ExitStatus.FAILED;
        }

        System.out.println("Arquivo salvo com sucesso, destino: " + path);

        return ExitStatus.COMPLETED;
    }
}
