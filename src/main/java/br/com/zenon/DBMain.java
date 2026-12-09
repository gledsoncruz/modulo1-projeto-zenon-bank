package br.com.zenon;

import br.com.zenon.ingestor.TransactionIngestor;
import br.com.zenon.model.Transaction;
import br.com.zenon.model.TransactionCustomer;
import br.com.zenon.model.TransactionTypeEnum;
import br.com.zenon.repository.TransactionSQLRepository;
import br.com.zenon.util.Constantes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class DBMain {

    static void main() {
//        Connection connection = ConnectionFactory.getConnection();
        ConnectionFactory.getConnection();
        IO.println("Conectado com o bando de dados");

        String strBusca = "C1305486145";

        TransactionSQLRepository repo = new TransactionSQLRepository();
//        Optional<Transaction> transaction = repo.findByOriginName(strBusca);
//        transaction.ifPresentOrElse(IO::println, () -> IO.println("Transacao nao encontrada para o nome: " + strBusca));
//
//        Transaction saveTransaction = new Transaction(777, TransactionTypeEnum.PAYMENT, BigDecimal.valueOf(1000.0),
//                new TransactionCustomer("GLE07121978", new BigDecimal("646363.12"), new BigDecimal("0.0")),
//                new TransactionCustomer("FLA11031988", new BigDecimal("45444.12"), new BigDecimal("2455440.0")),
//                true, false);
//
//        repo.save(saveTransaction);
        TransactionIngestor transactionIngestor = new TransactionIngestor();
        long startTime = System.nanoTime();
        List<Transaction> transactions = transactionIngestor.read(Constantes.FILE_COMPLETE_DATA_CSV, Constantes.TRANSACTION_LIMIT);
        IO.println("Iniciando inserts");
        transactions.forEach(repo::save);
        long endTime = System.nanoTime();
//        IO.println(transactionOrigin);
        double totalTimeMs = (endTime - startTime) / 1_000_000.0;
        IO.println("Tempo de inserts em ms: " + totalTimeMs);


    }

}
