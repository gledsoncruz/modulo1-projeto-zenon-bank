package br.com.zenon;

import br.com.zenon.ingestor.TransactionReport;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReportMain {

    static void main() {

        Locale locale = Locale.of("en", "br");
        NumberFormat numberFormat = NumberFormat.getIntegerInstance(locale);
        NumberFormat currencyFormat = DecimalFormat.getCurrencyInstance(locale);
        currencyFormat.setCurrency(Currency.getInstance("USD"));

        ResourceBundle resourceBundle = ResourceBundle.getBundle("report", locale);

        final String FILE_COMPLETE_DATA_CSV = "data/PS_20174392719_1491204439457_log.csv";

        TransactionReport transactionReport = new TransactionReport();
        TransactionReport.Statistics statistics = transactionReport.generateReport(FILE_COMPLETE_DATA_CSV);

        String fmtTotalTransaction = numberFormat.format(statistics.totalTransactions());
        String fmtTotalFrauds = numberFormat.format(statistics.totalFrauds());
        String fmtTotalAmount = currencyFormat.format(statistics.totalAmount());

        String msgTotalTransactions = resourceBundle.getString("label.total.lines");
        String msgTotalFrauds = resourceBundle.getString("label.total.frauds");
        String msgTotalAmount = resourceBundle.getString("label.total.transactions");

        IO.println("""
                %s: %s
                %s: %s
                %s: %s
                """.formatted(
                msgTotalTransactions, fmtTotalTransaction,
                msgTotalFrauds, fmtTotalFrauds,
                msgTotalAmount, fmtTotalAmount));

    }
}
