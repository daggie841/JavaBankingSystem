import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    // SAVE ONE TRANSACTION (uses the caller's connection so it commits
    // together with the balance update)
    public void insert(Connection conn, String accountNumber,
                       Transaction transaction) throws SQLException {

        String sql = """
            INSERT INTO transactions
            (transaction_id, account_number, transaction_type,
             amount, balance_after, transaction_date)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, transaction.getTransactionId());
            stmt.setString(2, accountNumber);
            stmt.setString(3, transaction.getTransactionType());
            stmt.setBigDecimal(4, transaction.getAmount());
            stmt.setBigDecimal(5, transaction.getBalanceAfterTransaction());
            stmt.setTimestamp(6,
                Timestamp.valueOf(transaction.getTransactionDate()));

            stmt.executeUpdate();
        }
    }

    // LOAD HISTORY FOR AN ACCOUNT (oldest first)
    public List<Transaction> findByAccount(String accountNumber)
            throws SQLException {

        List<Transaction> history = new ArrayList<>();

        String sql = """
            SELECT transaction_id, transaction_type, amount,
                   balance_after, transaction_date
            FROM transactions
            WHERE account_number = ?
            ORDER BY transaction_date ASC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    history.add(new Transaction(
                        rs.getString("transaction_id"),
                        rs.getString("transaction_type"),
                        rs.getBigDecimal("amount"),
                        rs.getBigDecimal("balance_after"),
                        rs.getTimestamp("transaction_date").toLocalDateTime()
                    ));
                }
            }
        }

        return history;
    }
}
