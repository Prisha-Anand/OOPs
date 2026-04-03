# BankSystem

A comprehensive banking system implemented in Java, demonstrating object-oriented programming principles, multithreading, and robust transaction handling.

## Table of Contents
- [Overview](#overview)
- [Architecture & OOP Design](#architecture--oop-design)
- [Core Functionalities](#core-functionalities)
- [Multithreading Implementation](#multithreading-implementation)
- [Edge Cases Handled](#edge-cases-handled)
- [Test Scenarios](#test-scenarios)
- [Usage](#usage)
- [Dependencies](#dependencies)

## Overview

The BankSystem is a thread-safe banking application that supports multiple account types (Savings and Checking) with features like deposits, withdrawals, transfers, interest application, and transaction history. It uses separate class objects for encapsulation and includes a cron job stub for scheduled interest application to avoid computational overhead during real-time transactions.

## Architecture & OOP Design

### Separate Class Objects
The system leverages object-oriented programming with dedicated classes for each major component:

- **`Account`**: Encapsulates account details including balance, transaction history, monthly counters, and reset dates. Provides getters/setters for all fields.
- **`Transaction`**: Represents individual transactions with ID, timestamp, type, amount, balances, status, and reason. Immutable after creation.
- **`MonthlyInterestJob`**: A Runnable implementation that schedules interest application using `ScheduledExecutorService`. Acts as a cron stub for daily interest computation in production environments.

This design avoids computation overhead by separating interest calculation from deposit/withdraw operations, allowing scheduled batch processing instead of real-time calculations.

### Banking System Implementation

The `Bank` class serves as the central controller, managing accounts and operations:

#### Core Methods

- **`openAccount(String customerName, AccountType accountType, double initialDeposit)`**: Creates a new account with validation (e.g., minimum $100 for Savings). Returns account number or null on failure.
- **`closeAccount(String accountNumber)`**: Closes an account if balance is zero. Returns boolean success status.
- **`applyMonthlyInterest()`**: Applies 2% interest to Savings accounts, resets counters, and updates next reset date. Designed for scheduled execution.
- **`deposit(String accountNumber, double amount)`**: Deposits funds with validation, fee handling for Checking accounts, and transaction logging.
- **`withdraw(String accountNumber, double amount)`**: Withdraws funds with account-specific rules (minimum balance for Savings, withdrawal limits).
- **`transfer(String fromAccountNumber, String toAccountNumber, double amount)`**: Transfers between accounts using withdraw/deposit logic with deadlock prevention.
- **`getTransactionHistory(String accountNumber, LocalDateTime startDate, LocalDateTime endDate)`**: Retrieves filtered transaction history for an account.
- **`generateMonthlyStatement(String accountNumber)`**: Prints a monthly statement for an account covering the past 30 days.

## Multithreading Implementation

### Why Multithreading?
The system supports concurrent operations to handle multiple users simultaneously, ensuring data consistency and preventing race conditions in a multi-threaded environment.

### How It's Implemented
- **Thread-Safe Data Structures**: Uses `ConcurrentHashMap` for account storage to allow concurrent reads/writes without external synchronization.
- **Fine-Grained Locking**: Each account operation uses `synchronized(account)` blocks to ensure atomicity per account, allowing parallel operations on different accounts.
- **Deadlock Prevention**: Transfer operations acquire locks in consistent order (by account number) to prevent deadlocks.
- **ExecutorService**: Utilizes `ScheduledExecutorService` for the interest job and `FixedThreadPool` for concurrency testing.
- **Atomic Counters**: `AtomicLong` for generating unique account and transaction IDs.

## Edge Cases Handled

The system robustly handles various edge cases to ensure reliability:

- **Account Creation**: Validates minimum initial deposit for Savings accounts ($100).
- **Transaction Fees**: Checking accounts incur $2.50 fee after 10 monthly transactions; pre-checks balance to prevent overdraft.
- **Savings Restrictions**: Enforces $100 minimum balance, limits to 5 withdrawals per 30-day period.
- **Invalid Operations**: Rejects negative/zero amounts, insufficient funds, and non-existent accounts.
- **Transfer Validation**: Checks both source and destination accounts, handles fee implications.
- **Concurrency Safety**: Prevents race conditions during simultaneous operations on the same account.
- **Balance Consistency**: All operations update balances atomically and log transactions for audit trails.
- **Failed Transactions**: Records failed attempts with reasons for transparency.

## Test Scenarios

The `Main.java` file includes comprehensive test scenarios demonstrating system capabilities:

### Edge Case Testing
- **Minimum Deposit Violation**: Attempts to open Savings account with insufficient funds.
- **Transaction Fee Trigger**: Performs 11 deposits on Checking account to trigger $2.50 fee.
- **Withdrawal Limits**: Tests Savings withdrawal restrictions (balance minimum, count limits).
- **Transfer Operations**: Validates fund movement between accounts with fee considerations.

### Concurrency Testing
- **Multi-Threaded Operations**: Uses 20-thread pool to simulate concurrent deposits, withdrawals, and transfers across 4 accounts.
- **Verification Logic**: Post-test checks ensure balance consistency, transaction counts, and account invariants.
- **Failure Detection**: Identifies any inconsistencies from concurrent operations.

### Interest Job Testing
- **Manual Execution**: Triggers interest application on a test Savings account.
- **State Verification**: Confirms interest calculation (2% of balance), counter resets, and date updates.

### Sample Output Validation
Tests verify transaction history retrieval, balance updates, and error handling across all operations.

## Usage

```java
// Initialize bank
Bank bank = new Bank();

// Create accounts
String savingsAcc = bank.openAccount("John Doe", AccountType.SAVINGS, 1000.0);
String checkingAcc = bank.openAccount("Jane Doe", AccountType.CHECKING, 500.0);

// Perform operations
bank.deposit(savingsAcc, 100.0);
bank.withdraw(checkingAcc, 50.0);
bank.transfer(savingsAcc, checkingAcc, 200.0);

// Schedule interest (production)
MonthlyInterestJob job = new MonthlyInterestJob(bank);
job.scheduleDaily();

// Get history
List<Transaction> history = bank.getTransactionHistory(savingsAcc, startDate, endDate);

// Print a monthly statement (last 30 days)
bank.generateMonthlyStatement(savingsAcc);
```

## Dependencies

- Java 8+ (utilizes `LocalDateTime`, `ConcurrentHashMap`, `ExecutorService`)
- No external libraries required

## Running the Application

Compile and run from the BankSystem directory:

```bash
javac *.java
java BankingTest
```

The main method executes all test scenarios and prints results to console.


