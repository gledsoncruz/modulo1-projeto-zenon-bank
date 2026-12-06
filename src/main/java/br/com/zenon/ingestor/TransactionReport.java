package br.com.zenon.ingestor;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TransactionReport {

    private record ReportTransaction(BigDecimal ammount, boolean isFraud) {}

    public record Statistics(long totalTransactions, long totalFrauds, BigDecimal totalAmount){}


    public Statistics generateReport(String filename) {
        Path path = Paths.get(filename);
        try(Stream<String> lines = Files.lines(path)) {
//            long totalTransactions = getTransactionList(lines, 0).count();
            return getTransactionList(lines, 0)
                    .reduce(
                            new Statistics(0,0,BigDecimal.ZERO),//executa somente na primeira vez
                            (Statistics acc, ReportTransaction rt) -> {
                                return new Statistics(
                                        acc.totalTransactions + 1,
                                        acc.totalFrauds + (rt.isFraud ? 1 : 0),
                                        acc.totalAmount.add(rt.ammount));
                            }, (Statistics s1, Statistics s2) -> s1
                    );
//            return new Statistics(totalTransactions, totalFrauds, BigDecimal.ZERO);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo " + filename, e);
        }
    }

    private Stream<ReportTransaction> getTransactionList(Stream<String> lines, int limit) {
        Stream<String> stream = lines
                .skip(1);

        if (limit > 0) {
            stream = stream.limit(limit);
        }

        return stream
                .map(this::getReportTransaction)
                .flatMap(Optional::stream);
    }

    private Optional<ReportTransaction> getReportTransaction(String line) {

        try {
            String[] chunks = line.split(",", -1);

            if (chunks.length != 11) {
                throw new IllegalArgumentException(
                        "Invalid number of fields: " + chunks.length);
            }

            BigDecimal amount = new BigDecimal(chunks[2]);
            boolean isFraud = "1".equals(chunks[9].trim());

            return Optional.of(new ReportTransaction(amount, isFraud));

        } catch (IllegalArgumentException e) {
            System.err.printf(
                    "Erro: %s | %s: %s%n",
                    line,
                    e.getClass().getName(),
                    e.getMessage()
            );

            return Optional.empty();
        }
    }
}
