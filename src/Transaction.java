import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {

    private String transactionId;
    private String transactionType;
    private BigDecimal amount;
    private LocalDateTime transactionDate;
    private BigDecimal balanceAfterTransaction;

    // For brand-new transactions (date is set to now)
    public Transaction(String transactionId, String transactionType,
                       BigDecimal amount, BigDecimal balanceAfterTransaction) {

        this(transactionId, transactionType, amount,
             balanceAfterTransaction, LocalDateTime.now());
    }

    // For transactions loaded from the database (keeps the saved date)
    public Transaction(String transactionId, String transactionType,
                       BigDecimal amount, BigDecimal balanceAfterTransaction,
                       LocalDateTime transactionDate) {

        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfterTransaction = balanceAfterTransaction;
        this.transactionDate = transactionDate;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public BigDecimal getBalanceAfterTransaction() {
        return balanceAfterTransaction;
    }

    public void displayTransaction() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        System.out.println("--------------------------------");
        System.out.println("Transaction ID: " + transactionId);
        System.out.println("Type: " + transactionType);
        System.out.println("Amount: KSh " + amount.toPlainString());
        System.out.println("Date: " + transactionDate.format(formatter));
        System.out.println("Balance After: KSh "
                + balanceAfterTransaction.toPlainString());
        System.out.println("--------------------------------");
    }
}
