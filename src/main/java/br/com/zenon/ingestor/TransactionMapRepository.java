package br.com.zenon.ingestor;

import br.com.zenon.model.Transaction;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TransactionMapRepository implements TransactionRepository {

    private final Map<String, Transaction> transactionByOriginName;

    public TransactionMapRepository(List<Transaction>  transactions) {
        Objects.requireNonNull(transactions);
        this.transactionByOriginName = transactions
                .stream()
                .collect(Collectors.toMap(t -> t.origin().name(), Function.identity()));

    }

    @Override
    public void save(Transaction transaction) {
        this.transactionByOriginName.putIfAbsent(transaction.origin().name(), transaction); //putIfAbsent só adiciona se não existir para evitar sobrescrita da chave
    }

    @Override
    public Optional<Transaction> findByOriginName(String name) {
        return Optional.ofNullable(transactionByOriginName.get(name));
    }
}
