import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Account {

    private String accountNumber;
    private String accountHolderName;
    private BigDecimal balance;
    private final String passwordHash;

    private List<Transaction> transactions;

    // New account: balance starts at zero
    public Account(String accountNumber, String accountHolderName) {
        this(accountNumber, accountHolderName, BigDecimal.ZERO);
    }

    // Existing account loaded from the database
    public Account(String accountNumber, String accountHolderName,
                   BigDecimal balance) {
        this(accountNumber, accountHolderName, balance, null);
    }

    public Account(String accountNumber, String accountHolderName,
                   BigDecimal balance, String passwordHash) {

        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = (balance == null) ? BigDecimal.ZERO : balance;
        this.passwordHash = passwordHash;
        this.transactions = new ArrayList<>();
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    String getPasswordHash() {
        return passwordHash;
    }

    public boolean hasPassword() {
        return passwordHash != null && !passwordHash.isEmpty();
    }

    public boolean verifyPassword(String password) {
        return PasswordHasher.verify(password, passwordHash);
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    // Used by Bank to fill in the history loaded from the database
    public void loadTransactions(List<Transaction> history) {
        transactions.clear();
        transactions.addAll(history);
    }

    private String generateTransactionId() {
        return UUID.randomUUID().toString();
    }

    private static void requirePositive(BigDecimal amount, String label) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                label + " must be greater than zero."
            );
        }

        // The database stores 2 decimal places
        if (amount.stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                label + " cannot have more than 2 decimal places."
            );
        }
    }

    private Transaction record(String type, BigDecimal amount) {

        Transaction transaction = new Transaction(
            generateTransactionId(),
            type,
            amount,
            balance
        );

        transactions.add(transaction);

        return transaction;
    }

    // Each method below changes the in-memory account and returns the
    // new Transaction so Bank can save the balance + transaction to PostgreSQL.

    public Transaction deposit(BigDecimal amount) {

        requirePositive(amount, "Deposit");

        balance = balance.add(amount);

        return record("DEPOSIT", amount);
    }

    public Transaction withdraw(BigDecimal amount) {

        requirePositive(amount, "Withdrawal");

        if (amount.compareTo(balance) > 0) {
            throw new IllegalArgumentException("Insufficient balance!");
        }

        balance = balance.subtract(amount);

        return record("WITHDRAWAL", amount);
    }

    public Transaction creditLoan(BigDecimal amount) {

        requirePositive(amount, "Loan amount");

        balance = balance.add(amount);

        return record("LOAN DISBURSEMENT", amount);
    }

    public Transaction repayLoan(BigDecimal amount) {

        requirePositive(amount, "Repayment");

        if (amount.compareTo(balance) > 0) {
            throw new IllegalArgumentException(
                "Insufficient account balance for repayment!"
            );
        }

        balance = balance.subtract(amount);

        return record("LOAN REPAYMENT", amount);
    }

    public Transaction deductOverdueLoan(BigDecimal amount) {

        requirePositive(amount, "Overdue loan deduction");

        if (amount.compareTo(balance) > 0) {
            throw new IllegalArgumentException(
                "Insufficient account balance for overdue deduction!"
            );
        }

        balance = balance.subtract(amount);

        return record("OVERDUE LOAN DEDUCTION", amount);
    }

    // Display transaction history
    public void displayTransactionHistory() {

        if (transactions.isEmpty()) {

            System.out.println("No transactions found.");
            return;
        }

        System.out.println("\n===== TRANSACTION HISTORY =====");

        for (Transaction transaction : transactions) {
            transaction.displayTransaction();
        }
    }
}
