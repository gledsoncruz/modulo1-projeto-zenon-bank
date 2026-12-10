package br.com.zenon.ingestor;

import br.com.zenon.model.Transaction;
import br.com.zenon.model.TransactionCustomer;
import br.com.zenon.model.TransactionTypeEnum;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static br.com.zenon.util.Constantes.LINE_BATCH_SIZE;

public class EfficientTransactionIngestor {

    private final Semaphore dbPermits = new Semaphore(10);

    public void readAsBatchStream(String filename, int limit, Consumer<List<Transaction>> batchConsumer) {
        Path path = Paths.get(filename);
        try (ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();
             Stream<String> lines = Files.lines(path)) {

            Iterator<String> iterator = lines.iterator();
            if (iterator.hasNext()) iterator.next(); //skip 1

            List<String> lineBatch  = new ArrayList<>(LINE_BATCH_SIZE);
            //int count = 0;
            while (iterator.hasNext() ) { //&& count < limit
                String line = iterator.next();
                lineBatch.add(line);
                final List<String> currentLineBatch = List.copyOf(lineBatch);
                if (lineBatch.size() >= LINE_BATCH_SIZE) {
                    executorService.submit(() -> {
                        try {
                            executeBatch(currentLineBatch, batchConsumer);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                    lineBatch.clear();
                }
                //count++;
            }

            if (!lineBatch.isEmpty()) {
                final List<String> currentLineBatch = List.copyOf(lineBatch);
                executorService.submit(() -> executeBatch(currentLineBatch, batchConsumer));
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo " + filename, e);
        }
    }

    private void executeBatch(List<String> lineBatch, Consumer<List<Transaction>> batchConsumer) {
        List<Transaction> transactionsBatch = lineBatch
                .stream()
                .map(this::getTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
        try {
            dbPermits.acquire();
            try {
                batchConsumer.accept(transactionsBatch);
            } finally {
                dbPermits.release();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
//            throw new RuntimeException(e);
        }
    }


    public void readAsStream(String filename, int limit, Consumer<Transaction> consumer) {
        Path path = Paths.get(filename);
        try (Stream<String> lines = Files.lines(path)) {

            lines
                .skip(1)
                .limit(limit)
                .map(this::getTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .forEach(consumer);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo " + filename, e);
        }
    }

    private List<Transaction> getTransactionList(List<String> lines, int limit) {
        Stream<String> stream = lines.stream()
                .skip(1);

        if (limit > 0) {
            stream = stream.limit(limit);
        }

        return stream
                .map(this::getTransaction)
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<Transaction> getTransaction(String line) {

        try {
            String[] chunks = line.split(",", -1);

            if (chunks.length != 11) {
                throw new IllegalArgumentException(
                        "Invalid number of fields: " + chunks.length);
            }

            int step = Integer.parseInt(chunks[0]);
            TransactionTypeEnum type = TransactionTypeEnum.valueOf(chunks[1]);
            BigDecimal amount = new BigDecimal(chunks[2]);
            TransactionCustomer transactionCustomerOrigin = new TransactionCustomer(chunks[3], new BigDecimal(chunks[4]), new BigDecimal(chunks[5]));
            TransactionCustomer transactionCustomerRecipient = new TransactionCustomer(chunks[6], new BigDecimal(chunks[7]), new BigDecimal(chunks[8]));
            boolean isFraud = "1".equals(chunks[9].trim());
            boolean isFlaggedFraud =  "1".equals(chunks[10].trim());

            return Optional.of(new Transaction(step, type, amount, transactionCustomerOrigin, transactionCustomerRecipient, isFraud, isFlaggedFraud));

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
