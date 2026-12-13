import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

public class Bank {

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    // Loans are still kept in memory
    private final ArrayList<LoanApplication> loanApplications =
            new ArrayList<>();

    // =========================================
    // ACCOUNT MANAGEMENT
    // =========================================

    public Account createAccount(String accountHolderName, String password) {

        if (accountHolderName == null ||
                accountHolderName.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Customer name cannot be empty."
            );
        }

        if (password == null || !password.matches("[0-9]{4}")) {
            throw new IllegalArgumentException(
                "Password must be exactly 4 digits."
            );
        }

        try {

            String accountNumber =
                    String.valueOf(accountDAO.getNextAccountNumber());

            Account createdAccount = new Account(
                accountNumber,
                accountHolderName.trim(),
                BigDecimal.ZERO,
                PasswordHasher.hash(password)
            );

            accountDAO.createAccount(createdAccount);

            System.out.println("Account created successfully!");
            System.out.println("Account Number: " + accountNumber);

            return createdAccount;

        } catch (SQLException e) {

            throw new BankException("Could not create account.", e);
        }
    }

    // Always loads the latest balance and history from PostgreSQL
    public Account findAccount(String accountNumber) {

        if (accountNumber == null ||
                accountNumber.trim().isEmpty()) {
            return null;
        }

        try {

            Account account =
                    accountDAO.findAccount(accountNumber.trim());

            if (account != null) {
                account.loadTransactions(
                    transactionDAO.findByAccount(
                        account.getAccountNumber()
                    )
                );
            }

            return account;

        } catch (SQLException e) {

            throw new BankException("Could not load account.", e);
        }
    }

    public void setOrChangePassword(String accountNumber,
                                    String currentPassword,
                                    String newPassword) {

        if (newPassword == null || !newPassword.matches("[0-9]{4}")) {
            throw new IllegalArgumentException(
                "Password must be exactly 4 digits."
            );
        }

        Account account = findAccount(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        if (account.hasPassword() &&
                !account.verifyPassword(currentPassword)) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        try {
            accountDAO.updatePasswordHash(
                account.getAccountNumber(),
                PasswordHasher.hash(newPassword)
            );
        } catch (SQLException e) {
            throw new BankException("Could not update account password.", e);
        }
    }

    public void resetPassword(String accountNumber, String newPassword) {

        if (newPassword == null || !newPassword.matches("[0-9]{4}")) {
            throw new IllegalArgumentException(
                "Password must be exactly 4 digits."
            );
        }

        Account account = findAccount(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        try {
            accountDAO.updatePasswordHash(
                account.getAccountNumber(),
                PasswordHasher.hash(newPassword)
            );
        } catch (SQLException e) {
            throw new BankException(
                "Could not reset account password.",
                e
            );
        }
    }

    private ArrayList<Account> getAllAccounts() {

        try {

            return accountDAO.getAllAccounts();

        } catch (SQLException e) {

            throw new BankException("Could not load accounts.", e);
        }
    }

    public ArrayList<Account> searchAccountsByName(String name) {

        ArrayList<Account> matchingAccounts = new ArrayList<>();

        if (name == null || name.trim().isEmpty()) {
            return matchingAccounts;
        }

        String searchName = name.trim().toLowerCase();

        for (Account account : getAllAccounts()) {

            if (account.getAccountHolderName()
                    .toLowerCase()
                    .contains(searchName)) {

                matchingAccounts.add(account);
            }
        }

        return matchingAccounts;
    }

    public void searchAccounts(String searchTerm) {

        if (searchTerm == null || searchTerm.trim().isEmpty()) {

            System.out.println("Search term cannot be empty!");
            return;
        }

        Account account = findAccount(searchTerm.trim());

        if (account != null) {

            displayAccountDetails(account);
            return;
        }

        ArrayList<Account> results =
                searchAccountsByName(searchTerm);

        if (results.isEmpty()) {

            System.out.println("No matching accounts found.");
            return;
        }

        for (Account result : results) {
            displayAccountDetails(result);
        }
    }

    private void displayAccountDetails(Account account) {

        System.out.println("-----------------------------");

        System.out.println(
            "Account Number: " + account.getAccountNumber()
        );

        System.out.println(
            "Account Holder: " + account.getAccountHolderName()
        );

        System.out.println(
            "Balance: KSh " + account.getBalance().toPlainString()
        );

        System.out.println("-----------------------------");
    }

    public void displayAllAccounts() {

        ArrayList<Account> accounts = getAllAccounts();

        if (accounts.isEmpty()) {

            System.out.println("No accounts registered yet.");
            return;
        }

        System.out.println("\n===== REGISTERED ACCOUNTS =====");

        for (Account account : accounts) {
            displayAccountDetails(account);
        }
    }

    // =========================================
    // DEPOSITS AND WITHDRAWALS
    // =========================================

    public void deposit(String accountNumber, BigDecimal amount) {

        Account account = requireAccount(accountNumber);

        Transaction transaction = account.deposit(amount);

        save(account, transaction);

        System.out.println("Deposit successful!");
    }

    public void withdraw(String accountNumber, BigDecimal amount) {

        Account account = requireAccount(accountNumber);

        Transaction transaction = account.withdraw(amount);

        save(account, transaction);

        System.out.println("Withdrawal successful!");
    }

    private Account requireAccount(String accountNumber) {

        Account account = findAccount(accountNumber);

        if (account == null) {
            throw new IllegalArgumentException("Account not found!");
        }

        return account;
    }

    // Saves the new balance AND the transaction in one database
    // transaction: either both are saved or neither is.
    private void save(Account account, Transaction transaction) {

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                accountDAO.updateBalance(
                    conn,
                    account.getAccountNumber(),
                    account.getBalance()
                );

                transactionDAO.insert(
                    conn,
                    account.getAccountNumber(),
                    transaction
                );

                conn.commit();

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new BankException(
                "Could not save the transaction. Nothing was changed.", e
            );
        }
    }

    // =========================================
    // LOAN APPLICATION MANAGEMENT
    // =========================================

    public void requestLoan(
            Account account,
            BigDecimal amount,
            String purpose,
            int termDays) {

        if (account == null) {

            throw new IllegalArgumentException("Invalid account.");
        }

        Account accountWithCurrentBalance =
                findAccount(account.getAccountNumber());

        if (accountWithCurrentBalance == null) {
            throw new IllegalArgumentException("Invalid account.");
        }

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "Loan amount must be greater than zero."
            );
        }

        if (amount.stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                "Loan amount cannot have more than 2 decimal places."
            );
        }

        if (amount.compareTo(accountWithCurrentBalance.getBalance()) > 0) {
            throw new IllegalArgumentException(
                "Loan amount cannot exceed the account's current savings."
            );
        }

        if (purpose == null || purpose.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Loan purpose cannot be empty."
            );
        }

        if (termDays != 1 && termDays != 7 && termDays != 30) {
            throw new IllegalArgumentException(
                "Loan term must be 1 day, 1 week, or 1 month."
            );
        }

        LoanApplication application = new LoanApplication(
            accountWithCurrentBalance.getAccountNumber(),
            amount,
            purpose,
            termDays
        );

        loanApplications.add(application);

        System.out.println("\nLoan application submitted successfully!");

        System.out.println(
            "Application ID: " + application.getLoanId()
        );

        System.out.println("Status: PENDING");
    }

    private LoanApplication findLoanApplication(String loanId) {

        if (loanId == null || loanId.trim().isEmpty()) {
            return null;
        }

        for (LoanApplication application : loanApplications) {

            if (application.getLoanId().equals(loanId.trim())) {
                return application;
            }
        }

        return null;
    }

    public void displayLoanApplications() {

        if (loanApplications.isEmpty()) {

            System.out.println("No loan applications found.");
            return;
        }

        System.out.println("\n===== ALL LOAN APPLICATIONS =====");

        for (LoanApplication application : loanApplications) {
            application.displayApplication();
        }
    }

    public void displayPendingLoans() {

        boolean found = false;

        System.out.println("\n===== PENDING LOAN APPLICATIONS =====");

        for (LoanApplication application : loanApplications) {

            if (application.getStatus().equals("PENDING")) {

                application.displayApplication();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No pending loan applications.");
        }
    }

    public void displayAccountLoans(String accountNumber) {

        if (accountNumber == null ||
                accountNumber.trim().isEmpty()) {

            System.out.println("Invalid account number.");
            return;
        }

        boolean found = false;

        for (LoanApplication application : loanApplications) {

            if (application.getAccountNumber()
                    .equals(accountNumber.trim())) {

                application.displayApplication();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No loan applications found.");
        }
    }

    // =========================================
    // LOAN APPROVAL AND REJECTION
    // =========================================

    public void approveLoan(String loanId) {

        LoanApplication application =
                findLoanApplication(loanId);

        if (application == null) {

            System.out.println("Loan application not found!");
            return;
        }

        if (!application.getStatus().equals("PENDING")) {

            System.out.println(
                "This application has already been reviewed."
            );
            return;
        }

        Account account =
                findAccount(application.getAccountNumber());

        if (account == null) {

            System.out.println("Customer account not found!");
            return;
        }

        if (application.getAmount().compareTo(account.getBalance()) > 0) {
            System.out.println(
                "Loan cannot be approved because the requested amount "
                + "exceeds the customer's current savings."
            );
            return;
        }

        Transaction transaction =
                account.creditLoan(application.getAmount());

        // If saving fails, an exception is thrown here and the
        // application stays PENDING.
        save(account, transaction);

        application.setStatus("APPROVED");

        System.out.println("Loan disbursed successfully!");
        System.out.println("\n===== LOAN APPROVED =====");

        System.out.println(
            "Customer: " + account.getAccountHolderName()
        );

        System.out.println(
            "Loan Amount: KSh " +
            application.getAmount().toPlainString()
        );

        System.out.println(
            "Interest (10%): KSh " +
            application.getInterestAmount().toPlainString()
        );

        System.out.println(
            "Total Repayment Due: KSh " +
            application.getTotalRepaymentDue().toPlainString()
        );

        System.out.println(
            "New Balance: KSh " +
            account.getBalance().toPlainString()
        );
    }

    public void rejectLoan(String loanId) {

        LoanApplication application =
                findLoanApplication(loanId);

        if (application == null) {

            System.out.println("Loan application not found!");
            return;
        }

        if (!application.getStatus().equals("PENDING")) {

            System.out.println(
                "This application has already been reviewed."
            );
            return;
        }

        application.setStatus("REJECTED");

        System.out.println("\nLoan application rejected.");
    }

    // =========================================
    // LOAN REPAYMENT MANAGEMENT
    // =========================================

    public void processOverdueLoans() {

        for (LoanApplication application : loanApplications) {

            if (!application.isOverdue(java.time.LocalDateTime.now())) {
                continue;
            }

            BigDecimal outstanding =
                    application.getOutstandingBalance();

            if (outstanding.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            Account account =
                    findAccount(application.getAccountNumber());

            if (account == null) {
                continue;
            }

            if (outstanding.compareTo(account.getBalance()) > 0) {
                continue;
            }

            Transaction transaction =
                    account.deductOverdueLoan(outstanding);

            save(account, transaction);
            application.recordRepayment(outstanding);

            System.out.println(
                "\nOverdue loan automatically deducted: KSh "
                + outstanding.toPlainString()
            );
            System.out.println(
                "Loan ID: " + application.getLoanId()
            );
        }
    }

    // Display approved loans that still have balances
    public void displayActiveLoans() {

        boolean found = false;

        System.out.println("\n===== ACTIVE LOANS =====");

        for (LoanApplication application : loanApplications) {

            if (application.getStatus().equals("APPROVED")) {

                application.displayApplication();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No active loans found.");
        }
    }

    // Display loans for a customer that can be repaid
    public void displayCustomerActiveLoans(String accountNumber) {

        boolean found = false;

        System.out.println("\n===== YOUR ACTIVE LOANS =====");

        for (LoanApplication application : loanApplications) {

            if (application.getAccountNumber().equals(accountNumber) &&
                    application.getStatus().equals("APPROVED")) {

                application.displayApplication();
                found = true;
            }
        }

        if (!found) {
            System.out.println("You have no outstanding approved loans.");
        }
    }

    // Process customer loan repayment
    public void makeLoanRepayment(
            String accountNumber,
            String loanId,
            BigDecimal repaymentAmount) {

        Account account = findAccount(accountNumber);

        if (account == null) {

            System.out.println("Account not found!");
            return;
        }

        LoanApplication application =
                findLoanApplication(loanId);

        if (application == null) {

            System.out.println("Loan application not found!");
            return;
        }

        if (!application.getAccountNumber()
                .equals(accountNumber)) {

            System.out.println(
                "This loan does not belong to the supplied account."
            );
            return;
        }

        if (!application.getStatus().equals("APPROVED")) {

            System.out.println(
                "Only approved outstanding loans can be repaid."
            );
            return;
        }

        if (repaymentAmount == null ||
                repaymentAmount.compareTo(BigDecimal.ZERO) <= 0) {

            System.out.println(
                "Repayment amount must be greater than zero."
            );
            return;
        }

        if (repaymentAmount.compareTo(
                application.getOutstandingBalance()) > 0) {

            System.out.println(
                "Repayment exceeds outstanding loan balance."
            );
            return;
        }

        if (repaymentAmount.compareTo(account.getBalance()) > 0) {

            System.out.println(
                "Insufficient account balance for repayment!"
            );
            return;
        }

        // Deduct money from customer account and save it
        Transaction transaction = account.repayLoan(repaymentAmount);
        save(account, transaction);

        // Update loan repayment records
        application.recordRepayment(repaymentAmount);

        System.out.println("Loan repayment successful!");
        System.out.println("\n===== REPAYMENT COMPLETED =====");

        System.out.println(
            "Amount Paid: KSh " + repaymentAmount.toPlainString()
        );

        System.out.println(
            "Total Repaid: KSh " +
            application.getAmountRepaid().toPlainString()
        );

        System.out.println(
            "Outstanding Balance: KSh " +
            application.getOutstandingBalance().toPlainString()
        );

        System.out.println(
            "Loan Status: " + application.getStatus()
        );
    }

    // =========================================
    // ADMIN LOAN REPORT
    // =========================================

    public void displayLoanReport() {

        BigDecimal totalApproved = BigDecimal.ZERO;
        BigDecimal totalInterest = BigDecimal.ZERO;
        BigDecimal totalRepaid = BigDecimal.ZERO;
        BigDecimal totalOutstanding = BigDecimal.ZERO;

        int pendingCount = 0;
        int approvedCount = 0;
        int rejectedCount = 0;
        int paidCount = 0;

        System.out.println("\n==================================");
        System.out.println("       JAVA BANK LOAN REPORT");
        System.out.println("==================================");

        if (loanApplications.isEmpty()) {

            System.out.println("No loan records available.");
            return;
        }

        for (LoanApplication application : loanApplications) {

            String status = application.getStatus();

            if (status.equals("PENDING")) {
                pendingCount++;
            }

            if (status.equals("REJECTED")) {
                rejectedCount++;
            }

            if (status.equals("APPROVED")) {
                approvedCount++;
            }

            if (status.equals("PAID")) {
                paidCount++;
            }

            if (status.equals("APPROVED") || status.equals("PAID")) {

                totalApproved = totalApproved.add(
                    application.getAmount()
                );

                totalInterest = totalInterest.add(
                    application.getInterestAmount()
                );

                totalRepaid = totalRepaid.add(
                    application.getAmountRepaid()
                );

                totalOutstanding = totalOutstanding.add(
                    application.getOutstandingBalance()
                );
            }
        }

        System.out.println(
            "Total Applications: " + loanApplications.size()
        );

        System.out.println("Pending Applications: " + pendingCount);
        System.out.println("Approved Active Loans: " + approvedCount);
        System.out.println("Rejected Applications: " + rejectedCount);
        System.out.println("Fully Paid Loans: " + paidCount);

        System.out.println("----------------------------------");

        System.out.println(
            "Total Loans Disbursed: KSh " +
            totalApproved.toPlainString()
        );

        System.out.println(
            "Total Interest Charged: KSh " +
            totalInterest.toPlainString()
        );

        System.out.println(
            "Total Repayments: KSh " +
            totalRepaid.toPlainString()
        );

        System.out.println(
            "Outstanding Loans: KSh " +
            totalOutstanding.toPlainString()
        );

        System.out.println("==================================");
    }
}
