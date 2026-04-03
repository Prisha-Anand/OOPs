
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;
class BankingTest{
public static void main(String args[]){
    Bank bank = new Bank();
    //Testing first edge case - enter amount less than 100 for savings
    String toAccount = bank.openAccount("Eve", AccountType.CHECKING, 50.0); 
    bank.openAccount("Eve",AccountType.SAVINGS,50.0); 

    //Testing second edge case - transaction fee for checking accounts after 10 transactions
    String accNum = bank.openAccount("Alice", AccountType.CHECKING, 500.0);
    for(int i=0; i<11; i++){
        bank.deposit(accNum, 10.0); 
    } 
    List<Transaction> history = bank.getTransactionHistory(accNum, LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
     for(Transaction txn : history){
            if(txn.getTimestamp().isAfter(LocalDateTime.now().minusDays(1)) && txn.getTimestamp().isBefore(LocalDateTime.now().plusDays(1))){
                System.out.println("Transaction ID: " + txn.getTransactionId() + ", Type: " + txn.getType() + ", Amount: " + txn.getAmount() + ", Status: " + txn.getStatus() + ", Reason: " + txn.getReason());
            }
        }

    //Testing third case - withdraw 
    System.out.println("Balance before withdrawal: " + bank.accounts.get(accNum).getBalance());
    bank.withdraw(accNum, 20.0);
    System.out.println("Balance after withdrawal: " + bank.accounts.get(accNum).getBalance());

    //Testing fourth case - transfer
    System.out.println("Balance before Transfer from Alice: " + bank.accounts.get(accNum).getBalance());
    System.out.println("Balance before Transfer to Eve: " + bank.accounts.get(toAccount).getBalance());
    bank.transfer(accNum, toAccount, 50.0);
    System.out.println("Balance after Transfer from Alice: " + bank.accounts.get(accNum).getBalance());
    System.out.println("Balance after Transfer to Eve: " + bank.accounts.get(toAccount).getBalance());

    // Testing failed transfer should not affect either account
    String failFrom = bank.openAccount("FailFrom", AccountType.CHECKING, 100.0);
    String failTo = bank.openAccount("FailTo", AccountType.CHECKING, 50.0);
    // Simulate a state where the destination account cannot accept another transaction fee
    Account failToAcc = bank.accounts.get(failTo);
    failToAcc.setMonthlyTransactionCount(10);
    failToAcc.setBalance(1.00);

    double failFromBefore = bank.accounts.get(failFrom).getBalance();
    double failToBefore = failToAcc.getBalance();
    bank.transfer(failFrom, failTo, 10.0);
    double failFromAfter = bank.accounts.get(failFrom).getBalance();
    double failToAfter = failToAcc.getBalance();

    if (failFromBefore == failFromAfter && failToBefore == failToAfter) {
        System.out.println("PASS: Failed transfer did not impact account balances.");
    } else {
        System.out.println("FAIL: Failed transfer impacted account balances.");
    }

    //Testing withdrawal from Savings 
    String savingsAcc = bank.openAccount("Bob", AccountType.SAVINGS, 200.0);
    System.out.println("Balance before withdrawal from savings: " + bank.accounts.get(savingsAcc).getBalance());
    bank.withdraw(savingsAcc, 300.0);
    System.out.println("Balance after withdrawal from savings: " + bank.accounts.get(savingsAcc).getBalance());     
    bank.deposit(savingsAcc, 1000.0);
    for(int i=0;i<6;i++){
        bank.withdraw(savingsAcc, 50.0);
    }
    List<Transaction> history1 = bank.getTransactionHistory(savingsAcc, LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
     for(Transaction txn : history1){
            if(txn.getTimestamp().isAfter(LocalDateTime.now().minusDays(1)) && txn.getTimestamp().isBefore(LocalDateTime.now().plusDays(1))){
                System.out.println("Transaction ID: " + txn.getTransactionId() + ", Type: " + txn.getType() + ", Amount: " + txn.getAmount() + ", Status: " + txn.getStatus() + ", Reason: " + txn.getReason());
            }
        }
    System.out.println("Balance after 6 withdrawals from savings: " + bank.accounts.get(savingsAcc).getBalance());
    // Concurrency Testing using Thread Pools
    System.out.println("\n--- Starting Concurrency Tests ---");

    // Create additional accounts for testing
    String acc1 = bank.openAccount("User1", AccountType.CHECKING, 1000.0);
    String acc2 = bank.openAccount("User2", AccountType.SAVINGS, 1000.0);
    String acc3 = bank.openAccount("User3", AccountType.CHECKING, 1000.0);
    String acc4 = bank.openAccount("User4", AccountType.SAVINGS, 1000.0);

    List<String> accountNumbers = List.of(acc1, acc2, acc3, acc4);

    ExecutorService executor = Executors.newFixedThreadPool(20);
    List<Future<?>> futures = new ArrayList<>();
    Random random = new Random();

    // Submit 10 concurrent tasks
    for (int i = 0; i < 20; i++) {
        futures.add(executor.submit(() -> {
            String fromAcc = accountNumbers.get(random.nextInt(accountNumbers.size()));
            String toAcc = accountNumbers.get(random.nextInt(accountNumbers.size()));
            while (fromAcc.equals(toAcc)) {
                toAcc = accountNumbers.get(random.nextInt(accountNumbers.size()));
            } 
            int operation = random.nextInt(3); // 0: deposit, 1: withdraw, 2: transfer    
            double amount = 10 + random.nextDouble() * 90; // 10-100

            try {
                switch (operation) {
                    case 0:
                        bank.deposit(fromAcc, amount);
                        break;
                    case 1:
                        bank.withdraw(fromAcc, amount);
                        break;
                    case 2:
                        bank.transfer(fromAcc, toAcc, amount);
                        break;
                }
            } catch (Exception e) {
                System.err.println("Exception in concurrent operation: " + e.getMessage());
            }
        }));
    }

    // Wait for all tasks to complete
    for (Future<?> future : futures) {
        try {
            future.get();
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Task failed: " + e.getMessage());
        }
    }

    executor.shutdown();
    try {
        if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
            executor.shutdownNow();
        }
    } catch (InterruptedException e) {
        executor.shutdownNow();
    }

    // Verification Measures
    System.out.println("\n--- Verification of Concurrency Test Results ---");
    boolean allPassed = true;

    for (String acc : accountNumbers) {
        Account account = bank.accounts.get(acc);
        double balance = account.getBalance();
        AccountType type = account.getAccountType();
        List<Transaction> history2 = account.getTransactionHistory();

        // Check minimum balance
        if (type == AccountType.SAVINGS && balance < 100.0) {
            System.out.println("FAIL: Savings account " + acc + " has balance below $100: " + balance);
            allPassed = false;
        } else if (type == AccountType.CHECKING && balance < 0.0) {
            System.out.println("FAIL: Checking account " + acc + " has negative balance: " + balance);
            allPassed = false;
        }

        // Verify balance consistency with transaction history
        double calculatedBalance = 1000.0;
        for (Transaction txn : history2) {
            if (txn.getStatus() == TransactionStatus.SUCCESS) {
                switch(txn.getType()) {
                    case DEPOSIT:
                        calculatedBalance += txn.getAmount();
                        break;
                    case WITHDRAWAL:
                    case FEE:
                        calculatedBalance -= Math.abs(txn.getAmount());
                        break;
                    case TRANSFER:
                        if (txn.getAmount() > 0) {
                            calculatedBalance += txn.getAmount(); // Incoming transfer
                        } else {
                            calculatedBalance -= Math.abs(txn.getAmount()); // Outgoing transfer
                        }
                        break;
                }
            }
        }

        if (Math.abs(calculatedBalance - balance) > 0.01) { // Allow small floating point tolerance
            System.out.println("FAIL: Account " + acc + " balance mismatch. Actual: " + balance + ", Calculated: " + calculatedBalance);
            allPassed = false;
        }

        // Check transaction count consistency
        long successfulTxns = history2.stream().filter(t -> t.getStatus() == TransactionStatus.SUCCESS).count();
        if (account.getMonthlyTransactionCount() > successfulTxns) {
            System.out.println("FAIL: Account " + acc + " transaction count mismatch. Recorded: " + account.getMonthlyTransactionCount() + ", Actual: " + successfulTxns);
            allPassed = false;
        }
    }

    if (allPassed) {
        System.out.println("PASS: All verification checks passed!");
    } else {
        System.out.println("FAIL: Some verification checks failed. Review the output above.");
    }

    // Print final balances after concurrency tests
    System.out.println("\nFinal Balances after Concurrency Tests:");
    for (String acc : accountNumbers) {
        System.out.println("Account " + acc + ": " + bank.accounts.get(acc).getBalance());
    }

    System.out.println("--- Concurrency Tests Completed ---");

    // Test MonthlyInterestJob
    
    System.out.println("\n--- Testing MonthlyInterestJob ---");

    String testSavings = bank.openAccount("TestSavings", AccountType.SAVINGS, 1000.0);
    bank.deposit(testSavings, 100.0); // Perform a transaction to increase count
    bank.deposit(testSavings, 50.0);  // Another to ensure count > 0

    Account testAccount = bank.accounts.get(testSavings);
    testAccount.setNextResetDate(LocalDateTime.now().minusDays(1));
    System.out.println("Before interest application:");
    System.out.println("  Balance: " + testAccount.getBalance());
    System.out.println("  Monthly Transaction Count: " + testAccount.getMonthlyTransactionCount());
    System.out.println("  Monthly Withdrawal Count: " + testAccount.getMonthlyWithdrawalCount());
    System.out.println("  Next Reset Date: " + testAccount.getNextResetDate());

    MonthlyInterestJob job = new MonthlyInterestJob(bank);
    job.run(); // Manually trigger the interest application

    System.out.println("After interest application:");
    System.out.println("  Balance: " + testAccount.getBalance());
    System.out.println("  Monthly Transaction Count: " + testAccount.getMonthlyTransactionCount());
    System.out.println("  Monthly Withdrawal Count: " + testAccount.getMonthlyWithdrawalCount());
    System.out.println("  Next Reset Date: " + testAccount.getNextResetDate());

    // Verify interest was applied correctly (2% of balance before interest)
    double expectedInterest = 1150.0 * 0.02; // 1000 + 100 + 50 = 1150
    double actualBalance = testAccount.getBalance();
    double expectedBalance = 1150.0 + expectedInterest;
    if (Math.abs(actualBalance - expectedBalance) < 0.01) {
        System.out.println("PASS: Interest applied correctly. Expected balance: " + expectedBalance + ", Actual: " + actualBalance);
    } else {
        System.out.println("FAIL: Interest calculation incorrect. Expected: " + expectedBalance + ", Actual: " + actualBalance);
    }

    // Verify counts were reset
    if (testAccount.getMonthlyTransactionCount() == 0 && testAccount.getMonthlyWithdrawalCount() == 0) {
        System.out.println("PASS: Transaction and withdrawal counts reset to 0");
    } else {
        System.out.println("FAIL: Counts not reset. Transaction count: " + testAccount.getMonthlyTransactionCount() + ", Withdrawal count: " + testAccount.getMonthlyWithdrawalCount());
    }

    job.shutdown();
    System.out.println("--- MonthlyInterestJob Test Completed ---");
    
    // scheduled.cancel(false);
    // job.shutdown();

    bank.generateMonthlyStatement(accNum);


}

}

