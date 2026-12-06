package br.com.zenon;

import br.com.zenon.ingestor.TransactionReport;

public class ReportMain {

    static void main() {

        final String FILE_COMPLETE_DATA_CSV = "data/PS_20174392719_1491204439457_log.csv";

        TransactionReport transactionReport = new TransactionReport();
        TransactionReport.Statistics statistics = transactionReport.generateReport(FILE_COMPLETE_DATA_CSV);

        IO.println("""
                Total de linhas: %d
                Total de fraudes: %d
                Valor total transacionado: %.2f
                """.formatted(statistics.totalTransactions(), statistics.totalFrauds(), statistics.totalAmount()));

    }
}
