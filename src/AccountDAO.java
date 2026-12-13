import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class AccountDAO {

    // CREATE ACCOUNT
    public void createAccount(Account account) throws SQLException {

        String sql = """
            INSERT INTO accounts
            (account_number, account_holder_name, balance, password_hash)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, account.getAccountNumber());
            stmt.setString(2, account.getAccountHolderName());
            stmt.setBigDecimal(3, account.getBalance());
            stmt.setString(4, account.getPasswordHash());

            stmt.executeUpdate();
        }
    }

    // FIND ACCOUNT (without transaction history)
    public Account findAccount(String accountNumber) throws SQLException {

        String sql = """
            SELECT account_number, account_holder_name, balance, password_hash
            FROM accounts
            WHERE account_number = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return new Account(
                        rs.getString("account_number"),
                        rs.getString("account_holder_name"),
                        rs.getBigDecimal("balance"),
                        rs.getString("password_hash"));
                }
            }
        }

        return null;
    }

    public void updatePasswordHash(String accountNumber, String passwordHash)
            throws SQLException {

        String sql = """
            UPDATE accounts
            SET password_hash = ?
            WHERE account_number = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, passwordHash);
            stmt.setString(2, accountNumber);

            if (stmt.executeUpdate() == 0) {
                throw new SQLException("Account not found: " + accountNumber);
            }
        }
    }

    // GET ALL ACCOUNTS
    public ArrayList<Account> getAllAccounts() throws SQLException {

        ArrayList<Account> accounts = new ArrayList<>();

        String sql = """
            SELECT account_number, account_holder_name, balance, password_hash
            FROM accounts
            ORDER BY account_number
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Account account = new Account(
                    rs.getString("account_number"),
                    rs.getString("account_holder_name"),
                    rs.getBigDecimal("balance"),
                    rs.getString("password_hash")
                );
                accounts.add(account);
            }
        }

        return accounts;
    }

        public void updateBalance(String accountNumber, BigDecimal newBalance)
            throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection()) {
            updateBalance(conn, accountNumber, newBalance);
        }
    }

        public void updateBalance(Connection conn, String accountNumber,
                              BigDecimal newBalance) throws SQLException {

        String sql = """
            UPDATE accounts
            SET balance = ?
            WHERE account_number = ?
            """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBigDecimal(1, newBalance);
            stmt.setString(2, accountNumber);

            if (stmt.executeUpdate() == 0) {
                throw new SQLException(
                    "Account not found: " + accountNumber
                );
            }
        }
    }

    // GENERATE NEXT ACCOUNT NUMBER
    public int getNextAccountNumber() throws SQLException {

        String sql = """
            SELECT COALESCE(MAX(account_number::BIGINT), 100000) + 1
            FROM accounts
            WHERE account_number ~ '^[0-9]+$'
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 100001;
    }
}
