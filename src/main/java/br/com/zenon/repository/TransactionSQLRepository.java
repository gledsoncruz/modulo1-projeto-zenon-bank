package br.com.zenon.repository;

import br.com.zenon.ConnectionFactory;
import br.com.zenon.ingestor.TransactionRepository;
import br.com.zenon.model.Transaction;
import br.com.zenon.model.TransactionCustomer;
import br.com.zenon.model.TransactionTypeEnum;
import br.com.zenon.util.Constantes;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class TransactionSQLRepository implements TransactionRepository {

    public void saveAll(List<Transaction> transactions) {

        Logger logger = Logger.getLogger(TransactionSQLRepository.class.getName());

        String sql = """
                INSERT INTO zenon_frauds.transactions (step, `type`, amount, name_orig, old_balance_org, new_balance_orig,
                name_dest, old_balance_dest, new_balance_dest, is_fraud, is_flagged_fraud)
                VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;
        try (Connection connection = ConnectionFactory.getConnection()) {
            connection.setAutoCommit(false);
            int count = 0;
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                for (Transaction transaction : transactions) {
                    ps.setInt(1, transaction.step());
                    ps.setString(2, transaction.type().name());
                    ps.setBigDecimal(3, transaction.amount());
                    ps.setString(4, transaction.origin().name());
                    ps.setBigDecimal(5, transaction.origin().oldBalance());
                    ps.setBigDecimal(6, transaction.origin().newBalance());
                    ps.setString(7, transaction.recipient().name());
                    ps.setBigDecimal(8, transaction.recipient().oldBalance());
                    ps.setBigDecimal(9, transaction.recipient().newBalance());
                    ps.setBoolean(10, transaction.isFraud());
                    ps.setBoolean(11, transaction.isFlaggedFraud());

                    //                    logger.info("Salvanco transação: " + transaction.step());

                    //                    ps.execute();
                    ps.addBatch();
                    count++;

                    if (count % Constantes.JDBC_BATCH_SIZE == 0) {
                        ps.executeBatch();
                        connection.commit();
                    }

                }
                ps.executeBatch();
                connection.commit();
                connection.setAutoCommit(true);

            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException("Erro ao executar rollback", ex);
                }
                throw new RuntimeException("Erro ao salvar transaction", e);
            }


        } catch (SQLException e) {
            throw new RuntimeException("Erro na conexão com o banco de dados", e);
        }


    }

    @Override
    public void save(Transaction transaction) {
        String sql = """
                INSERT INTO zenon_frauds.transactions (step, `type`, amount, name_orig, old_balance_org, new_balance_orig,
                name_dest, old_balance_dest, new_balance_dest, is_fraud, is_flagged_fraud)
                VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;

        try (
                Connection connection = ConnectionFactory.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql);
        ) {

            ps.setInt(1, transaction.step());
            ps.setString(2, transaction.type().name());
            ps.setBigDecimal(3, transaction.amount());
            ps.setString(4, transaction.origin().name());
            ps.setBigDecimal(5, transaction.origin().oldBalance());
            ps.setBigDecimal(6, transaction.origin().newBalance());
            ps.setString(7, transaction.recipient().name());
            ps.setBigDecimal(8, transaction.recipient().oldBalance());
            ps.setBigDecimal(9, transaction.recipient().newBalance());
            ps.setBoolean(10, transaction.isFraud());
            ps.setBoolean(11, transaction.isFlaggedFraud());
            ps.execute();


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public Optional<Transaction> findByOriginName(String name) {

        String sql = """
                SELECT id, step, `type`, amount, name_orig, old_balance_org, new_balance_orig, name_dest,
                old_balance_dest, new_balance_dest, is_fraud, is_flagged_fraud
                FROM zenon_frauds.transactions
                WHERE name_orig = ?
                ORDER BY step
                LIMIT 1;
                """;


        try (
                Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Transaction transaction = mapResultSetToTransaction(rs);
                    return Optional.of(transaction);

                } else {
                    IO.println("Transacao nao encontrada para o nome: " + name);
                    return Optional.empty();
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {

        int step = rs.getInt("step");
        String type = rs.getString("type");
        BigDecimal amount = rs.getBigDecimal("amount");
        String nameOrig = rs.getString("name_orig");
        BigDecimal oldBalanceOrig = rs.getBigDecimal("old_balance_org");
        BigDecimal newBalanceOrig = rs.getBigDecimal("new_balance_orig");
        String nameDest = rs.getString("name_dest");
        BigDecimal oldBalanceDest = rs.getBigDecimal("old_balance_dest");
        BigDecimal newBalanceDest = rs.getBigDecimal("new_balance_dest");
        TransactionCustomer transactionCustomer = new TransactionCustomer(nameOrig, oldBalanceOrig, newBalanceOrig);
        TransactionCustomer transactionRecipient = new TransactionCustomer(nameDest, oldBalanceDest, newBalanceDest);
        boolean isFraud = rs.getBoolean("is_fraud");
        boolean isFlaggedFraud = rs.getBoolean("is_flagged_fraud");

        return new Transaction(step, TransactionTypeEnum.valueOf(type), amount, transactionCustomer, transactionRecipient, isFraud, isFlaggedFraud);
    }
}
