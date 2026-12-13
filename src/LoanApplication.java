
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class LoanApplication {

    private static final BigDecimal INTEREST_RATE =
            new BigDecimal("0.10");

    private String loanId;
    private String accountNumber;
    private BigDecimal amount;
    private BigDecimal interestAmount;
    private BigDecimal amountRepaid;
    private BigDecimal outstandingBalance;
    private String purpose;
    private String status;
    private LocalDateTime applicationDate;
    private LocalDateTime dueDate;
    private int termDays;

    public LoanApplication(
            String accountNumber,
            BigDecimal amount,
            String purpose,
            int termDays) {

        this.loanId = UUID.randomUUID().toString();
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.interestAmount = amount.multiply(INTEREST_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        this.amountRepaid = BigDecimal.ZERO;
        this.outstandingBalance = amount.add(interestAmount)
                .setScale(2, RoundingMode.HALF_UP);
        this.purpose = purpose;
        this.status = "PENDING";
        this.applicationDate = LocalDateTime.now();
        this.termDays = termDays;
        this.dueDate = null;
    }

    public String getLoanId() {
        return loanId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getInterestAmount() {
        return interestAmount;
    }

    public BigDecimal getTotalRepaymentDue() {
        return amount.add(interestAmount);
    }

    public BigDecimal getAmountRepaid() {
        return amountRepaid;
    }

    public BigDecimal getOutstandingBalance() {
        return outstandingBalance;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public int getTermDays() {
        return termDays;
    }

    public boolean isOverdue(LocalDateTime now) {
        return "APPROVED".equals(status)
                && dueDate != null
                && now.isAfter(dueDate);
    }

    // Approve or reject an application
    public void setStatus(String status) {

        if (!this.status.equals("PENDING")) {
            throw new IllegalStateException(
                "This application has already been reviewed."
            );
        }

        if (!status.equals("APPROVED") &&
                !status.equals("REJECTED")) {

            throw new IllegalArgumentException(
                "Invalid loan decision."
            );
        }

        this.status = status;
        if ("APPROVED".equals(status)) {
            this.dueDate = LocalDateTime.now().plusDays(termDays);
        }
    }

    // Record a repayment
    public void recordRepayment(BigDecimal repaymentAmount) {

        if (!status.equals("APPROVED")) {
            throw new IllegalStateException(
                "This loan is not available for repayment."
            );
        }

        if (repaymentAmount == null ||
                repaymentAmount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "Repayment must be greater than zero."
            );
        }

        if (repaymentAmount.compareTo(outstandingBalance) > 0) {

            throw new IllegalArgumentException(
                "Repayment exceeds outstanding loan balance."
            );
        }

        amountRepaid = amountRepaid.add(repaymentAmount);

        outstandingBalance =
                outstandingBalance.subtract(repaymentAmount);

        if (outstandingBalance.compareTo(BigDecimal.ZERO) == 0) {
            status = "PAID";
        }
    }

    // Display loan details
    public void displayApplication() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        System.out.println("--------------------------------");
        System.out.println("Loan ID: " + loanId);
        System.out.println("Account Number: " + accountNumber);

        System.out.println("Loan Principal: KSh "
                + amount.toPlainString());

        System.out.println("Interest (10%): KSh "
                + interestAmount.toPlainString());

        System.out.println("Total Repayment Due: KSh "
                + getTotalRepaymentDue().toPlainString());

        System.out.println("Amount Repaid: KSh "
                + amountRepaid.toPlainString());

        System.out.println("Outstanding Balance: KSh "
                + outstandingBalance.toPlainString());

        System.out.println("Purpose: " + purpose);
        System.out.println("Status: " + status);
        System.out.println("Loan Term: " + termDays + " day"
                + (termDays == 1 ? "" : "s"));

        System.out.println("Application Date: "
                + applicationDate.format(formatter));
        if (dueDate != null) {
            System.out.println("Due Date: " + dueDate.format(formatter));
        }

        System.out.println("--------------------------------");
    }
}
