import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;

public class Account {
    private String accountNumber;
    private AccountType accountType;
    private String customerName;
    private double balance;
    private List<Transaction> transactionHistory;
    private int monthlyTransactionCount;
    private int monthlyWithdrawalCount;
    private LocalDateTime nextResetDate;

    public Account(String accountNumber, String customerName, AccountType accountType, double balance, LocalDateTime nextResetDate) {
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.accountType = accountType;
        this.balance = balance;
        this.transactionHistory = new ArrayList<>();
        this.monthlyTransactionCount = 0;
        this.monthlyWithdrawalCount = 0;
        this.nextResetDate = nextResetDate;
    }

    // Getters
    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public String getCustomerName() {
        return customerName;
    }

    public double getBalance() {
        return balance;
    }

    public List<Transaction> getTransactionHistory() {
        return transactionHistory;
    }

    public int getMonthlyTransactionCount() {
        return monthlyTransactionCount;
    }

    public int getMonthlyWithdrawalCount() {
        return monthlyWithdrawalCount;
    }

    // Setters
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void setTransactionHistory(List<Transaction> transactionHistory) {
        this.transactionHistory = transactionHistory;
    }

    public void setMonthlyTransactionCount(int monthlyTransactionCount) {
        this.monthlyTransactionCount = monthlyTransactionCount;
    }

    public void setMonthlyWithdrawalCount(int monthlyWithdrawalCount) {
        this.monthlyWithdrawalCount = monthlyWithdrawalCount;
    }


    public LocalDateTime getNextResetDate() {
        return nextResetDate;
    }

    public void setNextResetDate(LocalDateTime nextResetDate) {
        this.nextResetDate = nextResetDate;
    }
}