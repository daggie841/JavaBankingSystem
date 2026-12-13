
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AccountStatement {

    public static void generate(Account account) {

        List<Transaction> transactions = account.getTransactions();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        System.out.println("\n==============================================================");
        System.out.println("                    JAVA BANK");
        System.out.println("                  ACCOUNT STATEMENT");
        System.out.println("==============================================================");

        System.out.println("Account Number : " + account.getAccountNumber());
        System.out.println("Account Holder : " + account.getAccountHolderName());
        System.out.println("Current Balance: KSh " +
                account.getBalance().toPlainString());

        System.out.println("==============================================================");

        if (transactions.isEmpty()) {

            System.out.println("No transactions available.");

        } else {

            System.out.printf("%-12s %-12s %-18s %-14s%n",
                    "TYPE", "AMOUNT", "DATE", "BALANCE");

            System.out.println("--------------------------------------------------------------");
            for (Transaction transaction : transactions) {
                String date = transaction.getTransactionDate()
                        .format(formatter);
                BigDecimal amount = transaction.getAmount();
                System.out.printf(
                        "%-12s %-12s %-18s %-14s%n",
                        transaction.getTransactionType(),
                        amount.toPlainString(),
                        date,
                        transaction.getBalanceAfterTransaction()
                                .toPlainString()
                );
            }
        }

        System.out.println("==============================================================");
        System.out.println("              END OF ACCOUNT STATEMENT");
        System.out.println("==============================================================");
    }
}

