package br.com.zenon;

import br.com.zenon.ingestor.EfficientTransactionIngestor;
import br.com.zenon.ingestor.TransactionIngestor;
import br.com.zenon.model.Transaction;
import br.com.zenon.repository.TransactionSQLRepository;
import br.com.zenon.util.Constantes;

import java.util.List;

public class DBCargaOtimizadaMain {

    static void main() {

        TransactionSQLRepository repo = new TransactionSQLRepository();
        var transactionIngestor = new EfficientTransactionIngestor();
        long startTime = System.nanoTime();
        transactionIngestor.readAsBatchStream(Constantes.FILE_COMPLETE_DATA_CSV, Constantes.TRANSACTION_LIMIT, repo::saveAll);
        IO.println("Iniciando inserts");
//        repo.saveAll(transactions);
        long endTime = System.nanoTime();
        double totalTimeMs = (endTime - startTime) / 1_000_000.0;
        IO.println("Tempo de ingestão no BD em ms: " + totalTimeMs);


    }

}
