import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
class Bank{
    private static final AtomicLong accountIdGenerator = new AtomicLong(1);
    private static final AtomicLong transactionIdGenerator = new AtomicLong(1);
    Map<String, Account> accounts=new ConcurrentHashMap<>();

    public String openAccount(String customerName, AccountType accountType, double initialDeposit) {
        String accountNumber = String.valueOf(accountIdGenerator.getAndIncrement());
        LocalDateTime now = LocalDateTime.now();
        if(accountType == AccountType.SAVINGS && initialDeposit < 100) {
            System.out.println("Minimum initial deposit for SAVINGS account is $100");
            return null;
        }
        Account newAccount = new Account(accountNumber, customerName, accountType, initialDeposit, now.plusMonths(1));
        accounts.put(accountNumber, newAccount);
        return accountNumber;
    }
    public synchronized boolean closeAccount(String accountNumber) {
        if (accounts.containsKey(accountNumber)) {
            if(accounts.get(accountNumber).getBalance() > 0) {
                System.out.println("Account has remaining balance. Please withdraw before closing.");
                return false;
            }
            accounts.remove(accountNumber);
            return true;
        }
        System.out.println("Account does not exist");
        return false;
    }

    public void applyMonthlyInterest() {
        LocalDateTime now = LocalDateTime.now();
        for (Account account : accounts.values()) {
            if (account.getAccountType() != AccountType.SAVINGS) {
                continue;
            }

            synchronized (account) {
                while (!account.getNextResetDate().isAfter(now)) {
                    double balanceBeforeInterest = account.getBalance();
                    double interest = balanceBeforeInterest * 0.02;
                    account.setBalance(balanceBeforeInterest + interest);
                    Transaction interestTxn = new Transaction(String.valueOf(transactionIdGenerator.getAndIncrement()), now, TransactionType.INTEREST, interest, balanceBeforeInterest, account.getBalance(), TransactionStatus.SUCCESS, "Monthly interest");
                    account.getTransactionHistory().add(interestTxn);
                    account.setMonthlyTransactionCount(0);
                    account.setMonthlyWithdrawalCount(0);
                    account.setNextResetDate(account.getNextResetDate().plusMonths(1));
                }
            }
        }
    }

    public boolean deposit(String accountNumber, double amount) {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            System.out.println("Account not found");
            return false;
        }
        synchronized (account) {
            String failureReason = validateDeposit(account, amount);
            if (failureReason != null) {
                Transaction failedTxn = new Transaction(String.valueOf(transactionIdGenerator.getAndIncrement()), LocalDateTime.now(), TransactionType.DEPOSIT, amount, account.getBalance(), account.getBalance(), TransactionStatus.FAILED, failureReason);
                account.getTransactionHistory().add(failedTxn);
                return false;
            }

            double balanceBefore = account.getBalance();
            account.setBalance(balanceBefore + amount);
            account.setMonthlyTransactionCount(account.getMonthlyTransactionCount() + 1);
            Transaction txn = new Transaction(String.valueOf(transactionIdGenerator.getAndIncrement()), LocalDateTime.now(), TransactionType.DEPOSIT, amount, balanceBefore, account.getBalance(), TransactionStatus.SUCCESS, null);
            account.getTransactionHistory().add(txn);

            // Handle fee for CHECKING
            applyPostTransactionFee(account);
        }
        return true;
    }

    public boolean withdraw(String accountNumber, double amount) {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            System.out.println("Account not found");
            return false;
        }
        synchronized (account) {
            String failureReason = validateWithdrawal(account, amount);
            if (failureReason != null) {
                if (failureReason.equals("Invalid amount")) {
                    System.out.println("Invalid withdrawal amount");
                } else {
                    System.out.println(failureReason);
                }
                Transaction failedTxn = new Transaction(String.valueOf(transactionIdGenerator.getAndIncrement()), LocalDateTime.now(), TransactionType.WITHDRAWAL, amount, account.getBalance(), account.getBalance(), TransactionStatus.FAILED, failureReason);
                account.getTransactionHistory().add(failedTxn);
                return false;
            }

            double balanceBefore = account.getBalance();
            account.setBalance(balanceBefore - amount);
            account.setMonthlyTransactionCount(account.getMonthlyTransactionCount() + 1);
            if (account.getAccountType() == AccountType.SAVINGS) {
                account.setMonthlyWithdrawalCount(account.getMonthlyWithdrawalCount() + 1);
            }

            Transaction txn = new Transaction(String.valueOf(transactionIdGenerator.getAndIncrement()), LocalDateTime.now(), TransactionType.WITHDRAWAL, amount, balanceBefore, account.getBalance(), TransactionStatus.SUCCESS, null);
            account.getTransactionHistory().add(txn);

            // Handle fee for CHECKING
           applyPostTransactionFee(account);
        }
        return true;
    }
    public void transfer(String fromAccountNumber, String toAccountNumber, double amount) {
        if (!accounts.containsKey(fromAccountNumber) || !accounts.containsKey(toAccountNumber)) {
            System.out.println("One or both accounts not found");
            return;
        }
        if (amount <= 0) {
            Account fromAccount = accounts.get(fromAccountNumber);
            Transaction failedTxn = new Transaction(String.valueOf(transactionIdGenerator.getAndIncrement()), LocalDateTime.now(), TransactionType.TRANSFER, amount, fromAccount.getBalance(), fromAccount.getBalance(), TransactionStatus.FAILED, "Invalid amount");
            fromAccount.getTransactionHistory().add(failedTxn);
            return;
        }

        Account fromAccount = accounts.get(fromAccountNumber);
        Account toAccount = accounts.get(toAccountNumber);

        // To avoid deadlock, synchronize on accounts in order
        Account first = fromAccountNumber.compareTo(toAccountNumber) < 0 ? fromAccount : toAccount;
        Account second = first == fromAccount ? toAccount : fromAccount;

        synchronized (first) {
            synchronized (second) {
                // Pre-validate both sides so a failed transfer does not partially apply.
                String withdrawFailureReason = validateWithdrawal(fromAccount, amount);
                if (withdrawFailureReason != null) {
                    Transaction failedTxn = new Transaction(String.valueOf(transactionIdGenerator.getAndIncrement()), LocalDateTime.now(), TransactionType.TRANSFER, amount, fromAccount.getBalance(), fromAccount.getBalance(), TransactionStatus.FAILED, withdrawFailureReason);
                    fromAccount.getTransactionHistory().add(failedTxn);
                    return;
                }

                String depositFailureReason = validateDeposit(toAccount, amount);
                if (depositFailureReason != null) {
                    Transaction failedTxn = new Transaction(String.valueOf(transactionIdGenerator.getAndIncrement()), LocalDateTime.now(), TransactionType.TRANSFER, amount, fromAccount.getBalance(), fromAccount.getBalance(), TransactionStatus.FAILED, depositFailureReason);
                    fromAccount.getTransactionHistory().add(failedTxn);
                    return;
                }

                // Apply withdrawal
                double fromBalanceBefore = fromAccount.getBalance();
                fromAccount.setBalance(fromBalanceBefore - amount);
                fromAccount.setMonthlyTransactionCount(fromAccount.getMonthlyTransactionCount() + 1);
                if (fromAccount.getAccountType() == AccountType.SAVINGS) {
                    fromAccount.setMonthlyWithdrawalCount(fromAccount.getMonthlyWithdrawalCount() + 1);
                }
                Transaction fromTxn = new Transaction(String.valueOf(transactionIdGenerator.getAndIncrement()), LocalDateTime.now(), TransactionType.TRANSFER, -amount, fromBalanceBefore, fromAccount.getBalance(), TransactionStatus.SUCCESS, "Transfer to " + toAccountNumber);
                fromAccount.getTransactionHistory().add(fromTxn);
                applyPostTransactionFee(fromAccount);

                // Apply deposit
                double toBalanceBefore = toAccount.getBalance();
                toAccount.setBalance(toBalanceBefore + amount);
                toAccount.setMonthlyTransactionCount(toAccount.getMonthlyTransactionCount() + 1);
                Transaction toTxn = new Transaction(String.valueOf(transactionIdGenerator.getAndIncrement()), LocalDateTime.now(), TransactionType.TRANSFER, amount, toBalanceBefore, toAccount.getBalance(), TransactionStatus.SUCCESS, "Transfer from " + fromAccountNumber);
                toAccount.getTransactionHistory().add(toTxn);
                applyPostTransactionFee(toAccount);
            }
        }
    }

    private String validateWithdrawal(Account account, double amount) {
        if (amount <= 0) {
            return "Invalid amount";
        }

        if (account.getAccountType() == AccountType.SAVINGS) {
            if (account.getBalance() - amount < 100) {
                return "Insufficient balance (minimum $100 required)";
            } else if (account.getMonthlyWithdrawalCount() >= 5) {
                return "Maximum 5 withdrawals per 30-day period exceeded";
            }
        } else {
            if (account.getBalance() < amount) {
                return "Insufficient balance";
            }
        }

        // Pre-check for CHECKING account fee
        if (account.getAccountType() == AccountType.CHECKING && account.getMonthlyTransactionCount() + 1 > 10 && account.getBalance() < 2.50) {
            return "Insufficient balance for potential transaction fee";
        }

        return null;
    }

    private String validateDeposit(Account account, double amount) {
        if (amount <= 0) {
            return "Invalid amount";
        }

        // Pre-check for CHECKING account fee
        if (account.getAccountType() == AccountType.CHECKING && account.getMonthlyTransactionCount() + 1 > 10 && account.getBalance() < 2.50) {
            return "Insufficient balance for potential transaction fee";
        }

        return null;
    }

    private void applyPostTransactionFee(Account account) {
        if (account.getAccountType() == AccountType.CHECKING && account.getMonthlyTransactionCount() > 10) {
            double feeBalanceBefore = account.getBalance();
            if (feeBalanceBefore >= 2.50) {
                account.setBalance(feeBalanceBefore - 2.50);
                Transaction feeTxn = new Transaction(String.valueOf(transactionIdGenerator.getAndIncrement()), LocalDateTime.now(), TransactionType.FEE, -2.50, feeBalanceBefore, account.getBalance(), TransactionStatus.SUCCESS, "Transaction fee");
                account.getTransactionHistory().add(feeTxn);
            }
        }
    }
    public List<Transaction> getTransactionHistory(String accountNumber, LocalDateTime startDate, LocalDateTime endDate){
        if (!accounts.containsKey(accountNumber)) {
            System.out.println("Account not found");
            return new ArrayList<>();
        }
        Account account = accounts.get(accountNumber);
        
        return account.getTransactionHistory().stream()
                .filter(txn -> !txn.getTimestamp().isBefore(startDate) && !txn.getTimestamp().isAfter(endDate))
                .collect(Collectors.toList());
    }
    public void generateMonthlyStatement(String accountNumber) {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            System.out.println("Account not found");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime periodStart = now.minusDays(30);

        System.out.println("Monthly Statement for Account: " + accountNumber);
        System.out.println("Customer Name: " + account.getCustomerName());
        System.out.println("Account Type: " + account.getAccountType());
        System.out.println("Current Balance: $" + account.getBalance());
        System.out.println("Statement Period: " + periodStart + " - " + now);
        System.out.println("Transactions:");

        List<Transaction> history = account.getTransactionHistory();
        boolean hasTransactions = false;
        for (Transaction txn : history) {
            if (!txn.getTimestamp().isBefore(periodStart) && !txn.getTimestamp().isAfter(now)) {
                hasTransactions = true;
                System.out.println("Transaction ID: " + txn.getTransactionId() + ", Type: " + txn.getType() + ", Amount: " + txn.getAmount() + ", Status: " + txn.getStatus() + ", Reason: " + txn.getReason());
            }
        }

        if (!hasTransactions) {
            System.out.println("No transactions in this period");        
        
        }

    }
}