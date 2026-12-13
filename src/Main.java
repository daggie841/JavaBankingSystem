import java.math.BigDecimal;
import java.util.Scanner;

public class Main {

    private static final class ReturnToMenuException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private static String prompt(Scanner input, String label) {
        System.out.print(label + " (enter 0 to return): ");
        String value = input.nextLine().trim();

        if (value.equals("0")) {
            throw new ReturnToMenuException();
        }

        return value;
    }

    private static String promptPassword(Scanner input, String label) {
        System.out.print(label + " (enter 0 to return): ");
        String value = input.nextLine();

        if (value.trim().equals("0")) {
            throw new ReturnToMenuException();
        }

        return value;
    }

    private static boolean verifyAccountPassword(
            Scanner input,
            Account account) {

        if (!account.hasPassword()) {
            System.out.println(
                "This account has no password set. " +
                "Use option 13 to create one."
            );
            return false;
        }

        String accountPassword = promptPassword(
            input,
            "Enter account password"
        );

        if (!account.verifyPassword(accountPassword)) {
            System.out.println("Incorrect password!");
            return false;
        }

        return true;
    }

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        Bank bank = new Bank();

        int choice = 0;

        do {

            bank.processOverdueLoans();

            System.out.println("\n================================");
            System.out.println("       WELCOME TO JAVA BANK");
            System.out.println("================================");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. View Account (Password Required)");
            System.out.println("5. View All Accounts");
            System.out.println("6. View Transaction History");
            System.out.println("7. Generate Account Statement");
            System.out.println("8. Apply for a Loan");
            System.out.println("9. View Loan Applications");
            System.out.println("10. Admin Loan Approval");
            System.out.println("11. Make Loan Repayment");
            System.out.println("12. Admin Loan Report");
            System.out.println("13. Set or Change Password");
            System.out.println("14. Exit");
            System.out.println("0. Cancel / Return to Main Menu");
            System.out.println("================================");

            System.out.print("Enter your choice: ");

            String choiceInput = input.nextLine().trim();

            try {

                choice = Integer.parseInt(choiceInput);

            } catch (NumberFormatException e) {

                System.out.println("Invalid choice! Enter a number.");
                continue;
            }

            try {

                switch (choice) {

                    case 0:

                        System.out.println("You are already at the main menu.");
                        break;

                    // CREATE ACCOUNT
                    case 1: {

                        String name = prompt(input, "Enter customer name");

                        if (name.isEmpty()) {

                            System.out.println(
                                "Customer name cannot be empty!"
                            );

                        } else {

                            String password = promptPassword(
                                input,
                                "Create a 4-digit password"
                            );

                            String passwordConfirmation = promptPassword(
                                input,
                                "Confirm password"
                            );

                            if (!password.equals(passwordConfirmation)) {
                                System.out.println("Passwords do not match!");
                            } else if (!password.matches("[0-9]{4}")) {
                                System.out.println(
                                    "Password must be exactly 4 digits."
                                );
                            } else {
                                bank.createAccount(name, password);
                            }
                        }

                        break;
                    }

                    // DEPOSIT MONEY
                    case 2: {

                        String depositAccount = prompt(input, "Enter account number");

                        if (bank.findAccount(depositAccount) != null) {

                            try {

                                BigDecimal amount = new BigDecimal(
                                    prompt(input, "Enter amount")
                                );

                                bank.deposit(depositAccount, amount);

                            } catch (NumberFormatException e) {

                                System.out.println("Invalid amount!");

                            } catch (IllegalArgumentException e) {

                                System.out.println(e.getMessage());
                            }

                        } else {

                            System.out.println("Account not found!");
                        }

                        break;
                    }

                    // WITHDRAW MONEY
                    case 3: {

                        String withdrawAccount = prompt(input, "Enter account number");

                        Account withdrawalAccount =
                                bank.findAccount(withdrawAccount);

                        if (withdrawalAccount != null) {

                            if (!verifyAccountPassword(
                                    input,
                                    withdrawalAccount)) {
                                break;
                            }

                            try {

                                BigDecimal amount = new BigDecimal(
                                    prompt(input, "Enter amount")
                                );

                                bank.withdraw(withdrawAccount, amount);

                            } catch (NumberFormatException e) {

                                System.out.println("Invalid amount!");

                            } catch (IllegalArgumentException e) {

                                System.out.println(e.getMessage());
                            }

                        } else {

                            System.out.println("Account not found!");
                        }

                        break;
                    }

                    // CHECK BALANCE
                    case 4: {

                        String accountNumber = prompt(input, "Enter account number");

                        Account accountToCheck = bank.findAccount(accountNumber);

                        if (accountToCheck != null) {

                            if (!verifyAccountPassword(
                                    input,
                                    accountToCheck)) {
                                break;
                            }

                            System.out.println("\n===== ACCOUNT DETAILS =====");

                            System.out.println(
                                "Account Number: " +
                                accountToCheck.getAccountNumber()
                            );

                            System.out.println(
                                "Account Holder: " +
                                accountToCheck.getAccountHolderName()
                            );

                            System.out.println(
                                "Balance: KSh " +
                                accountToCheck.getBalance().toPlainString()
                            );

                        } else {

                            System.out.println("Account not found!");
                        }

                        break;
                    }

                    // VIEW ALL ACCOUNTS
                    case 5:

                        bank.displayAllAccounts();

                        break;

                    // TRANSACTION HISTORY
                    case 6: {

                        String historyAccountNumber = prompt(
                            input,
                            "Enter account number"
                        );

                        Account accountForHistory =
                                bank.findAccount(historyAccountNumber);

                        if (accountForHistory != null) {

                            if (!verifyAccountPassword(
                                    input,
                                    accountForHistory)) {
                                break;
                            }

                            accountForHistory.displayTransactionHistory();

                        } else {

                            System.out.println("Account not found!");
                        }

                        break;
                    }

                    // ACCOUNT STATEMENT
                    case 7: {

                        String statementAccountNumber = prompt(
                            input,
                            "Enter account number"
                        );

                        Account accountForStatement =
                                bank.findAccount(statementAccountNumber);

                        if (accountForStatement != null) {

                            if (!verifyAccountPassword(
                                    input,
                                    accountForStatement)) {
                                break;
                            }

                            AccountStatement.generate(accountForStatement);

                        } else {

                            System.out.println("Account not found!");
                        }

                        break;
                    }

                    // APPLY FOR LOAN
                    case 8: {

                        System.out.println("\n===== LOAN APPLICATION =====");

                        String loanAccountNumber = prompt(
                            input,
                            "Enter account number"
                        );

                        Account loanAccount =
                                bank.findAccount(loanAccountNumber);

                        if (loanAccount != null) {

                            if (!verifyAccountPassword(
                                    input,
                                    loanAccount)) {
                                break;
                            }

                            System.out.println(
                                "Account Holder: " +
                                loanAccount.getAccountHolderName()
                            );

                            String loanAmountInput = prompt(
                                input,
                                "Enter loan amount (KSh)"
                            );

                            String loanPurpose = prompt(
                                input,
                                "Enter loan purpose"
                            );

                            System.out.println("Choose loan term:");
                            System.out.println("1. 1 day");
                            System.out.println("2. 1 week");
                            System.out.println("3. 1 month");
                            String termChoice =
                                    prompt(input, "Enter term option");

                            try {

                                BigDecimal loanAmount =
                                        new BigDecimal(loanAmountInput);

                                int termDays;
                                if (termChoice.equals("1")) {
                                    termDays = 1;
                                } else if (termChoice.equals("2")) {
                                    termDays = 7;
                                } else if (termChoice.equals("3")) {
                                    termDays = 30;
                                } else {
                                    System.out.println(
                                        "Invalid loan term!"
                                    );
                                    break;
                                }

                                bank.requestLoan(
                                    loanAccount,
                                    loanAmount,
                                    loanPurpose,
                                    termDays
                                );

                            } catch (NumberFormatException e) {

                                System.out.println("Invalid loan amount!");

                            } catch (IllegalArgumentException e) {

                                System.out.println(e.getMessage());
                            }

                        } else {

                            System.out.println("Account not found!");
                        }

                        break;
                    }

                    // VIEW LOAN APPLICATIONS
                    case 9: {

                        System.out.println("\n===== LOAN APPLICATIONS =====");

                        System.out.println("1. View All Applications");
                        System.out.println("2. View Applications by Account");

                        String loanChoice = prompt(input, "Choose option");

                        if (loanChoice.equals("1")) {

                            bank.displayLoanApplications();

                        } else if (loanChoice.equals("2")) {

                            String searchAccount = prompt(
                                input,
                                "Enter account number"
                            );

                            Account searchAccountDetails =
                                    bank.findAccount(searchAccount);

                            if (searchAccountDetails != null) {

                                if (!verifyAccountPassword(
                                        input,
                                        searchAccountDetails)) {
                                    break;
                                }

                                bank.displayAccountLoans(searchAccount);

                            } else {

                                System.out.println("Account not found!");
                            }

                        } else {

                            System.out.println("Invalid option!");
                        }

                        break;
                    }

                    // ADMIN LOAN APPROVAL
                    case 10: {

                        System.out.println(
                            "\n===== ADMIN LOAN MANAGEMENT ====="
                        );

                        System.out.println("1. View Pending Applications");
                        System.out.println("2. Approve Loan");
                        System.out.println("3. Reject Loan");
                        System.out.println("4. View All Applications");
                        System.out.println("5. Reset User Account Password");
                        String adminChoice = prompt(input, "Choose option");

                        switch (adminChoice) {

                            case "1":

                                bank.displayPendingLoans();

                                break;

                            case "2":

                                bank.displayPendingLoans();

                                String approveLoanId = prompt(
                                    input,
                                    "Enter Loan ID"
                                );

                                bank.approveLoan(approveLoanId);

                                break;

                            case "3":

                                bank.displayPendingLoans();

                                String rejectLoanId = prompt(
                                    input,
                                    "Enter Loan ID"
                                );

                                bank.rejectLoan(rejectLoanId);

                                break;

                            case "4":

                                bank.displayLoanApplications();

                                break;

                            case "5":

                                String resetAccountNumber = prompt(
                                    input,
                                    "Enter user account number"
                                );

                                String resetPassword = promptPassword(
                                    input,
                                    "Enter new 4-digit password"
                                );

                                String resetConfirmation = promptPassword(
                                    input,
                                    "Confirm new password"
                                );

                                if (!resetPassword.equals(resetConfirmation)) {
                                    System.out.println(
                                        "Passwords do not match!"
                                    );
                                } else {
                                    try {
                                        bank.resetPassword(
                                            resetAccountNumber,
                                            resetPassword
                                        );
                                        System.out.println(
                                            "User account password reset successfully!"
                                        );
                                    } catch (IllegalArgumentException e) {
                                        System.out.println(e.getMessage());
                                    } catch (BankException e) {
                                        System.out.println(e.getMessage());
                                    }
                                }

                                break;

                            default:

                                System.out.println("Invalid option!");
                        }

                        break;
                    }

                    // MAKE LOAN REPAYMENT
                    case 11: {

                        System.out.println("\n===== LOAN REPAYMENT =====");

                        String repaymentAccount = prompt(
                            input,
                            "Enter account number"
                        );

                        Account repaymentCustomer =
                                bank.findAccount(repaymentAccount);

                        if (repaymentCustomer != null) {

                            if (!verifyAccountPassword(
                                    input,
                                    repaymentCustomer)) {
                                break;
                            }

                            System.out.println(
                                "Customer: " +
                                repaymentCustomer.getAccountHolderName()
                            );

                            System.out.println(
                                "Available Balance: KSh " +
                                repaymentCustomer.getBalance().toPlainString()
                            );

                            bank.displayCustomerActiveLoans(
                                repaymentAccount
                            );

                            String repaymentLoanId = prompt(
                                input,
                                "Enter Loan ID"
                            );

                            try {

                                BigDecimal repaymentAmount = new BigDecimal(
                                    prompt(input, "Enter repayment amount (KSh)")
                                );

                                bank.makeLoanRepayment(
                                    repaymentAccount,
                                    repaymentLoanId,
                                    repaymentAmount
                                );

                            } catch (NumberFormatException e) {

                                System.out.println(
                                    "Invalid repayment amount!"
                                );

                            } catch (IllegalArgumentException e) {

                                System.out.println(e.getMessage());
                            }

                        } else {

                            System.out.println("Account not found!");
                        }

                        break;
                    }

                    // ADMIN LOAN REPORT
                    case 12:

                        bank.displayLoanReport();

                        System.out.println("\n===== LOAN DETAILS =====");

                        bank.displayActiveLoans();

                        break;

                    // SET OR CHANGE ACCOUNT PASSWORD
                    case 13: {

                        String passwordAccountNumber = prompt(
                            input,
                            "Enter account number"
                        );

                        Account passwordAccount =
                                bank.findAccount(passwordAccountNumber);

                        if (passwordAccount == null) {
                            System.out.println("Account not found!");
                            break;
                        }

                        String currentPassword = null;
                        if (passwordAccount.hasPassword()) {
                            currentPassword = promptPassword(
                                input,
                                "Enter current password"
                            );
                        } else {
                            System.out.println(
                                "No password is set. Create a password now."
                            );
                        }

                        String newPassword = promptPassword(
                            input,
                            "Enter a new 4-digit password"
                        );

                        String passwordConfirmation = promptPassword(
                            input,
                            "Confirm new password"
                        );

                        if (!newPassword.equals(passwordConfirmation)) {
                            System.out.println("Passwords do not match!");
                        } else if (!newPassword.matches("[0-9]{4}")) {
                            System.out.println(
                                "Password must be exactly 4 digits."
                            );
                        } else {
                            try {
                                bank.setOrChangePassword(
                                    passwordAccountNumber,
                                    currentPassword,
                                    newPassword
                                );
                                System.out.println(
                                    "Password updated successfully!"
                                );
                            } catch (IllegalArgumentException e) {
                                System.out.println(e.getMessage());
                            }
                        }

                        break;
                    }

                    // EXIT
                    case 14:

                        System.out.println(
                            "Thank you for banking with Java Bank!"
                        );

                        break;

                    default:

                        System.out.println(
                            "Invalid choice! Select 1-14."
                        );
                }

            } catch (ReturnToMenuException e) {

                System.out.println("\nReturning to the main menu.");

            } catch (BankException e) {

                // Database problems: show a clear message, keep the app running
                System.out.println("\nDatabase error: " + e.getMessage());

                if (e.getCause() != null) {
                    System.out.println("Reason: " + e.getCause().getMessage());
                }
            }

        } while (choice != 14);

        input.close();
    }
}
