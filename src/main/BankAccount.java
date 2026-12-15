package main;

import java.util.ArrayList;
import java.util.Locale;

public class BankAccount {

    private double balance;
    private final ArrayList<String> transactionHistory;
    private double threshold;
    private boolean frozen;
    private boolean joint;
    private final SavingsGoal savingsGoal;

    public BankAccount() {
        balance = 0;
        transactionHistory = new ArrayList<>();
        threshold = 0;
        frozen = false;
        joint = false;
        savingsGoal = new SavingsGoal();
    }

    public void deposit(double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || !Double.isFinite(balance + amount)) {
            throw new IllegalArgumentException("Invalid deposit amount.");
        }
        balance += amount;
        transactionHistory.add(String.format(Locale.US, "Deposit: $%.2f", amount));
    }

    public double getBalance() {
        return balance;
    }

    public void withdraw(double amount) {
        decreaseBalance(amount, "Withdrawal:");
    }

    public void transferOut(double amount) {
        decreaseBalance(amount, "Transfer: Sent");
    }

    private void decreaseBalance(double amount, String type) {
        if (!Double.isFinite(amount) || amount <= 0 || amount > balance || frozen) {
            throw new IllegalArgumentException("Invalid withdrawal or frozen account.");
        }
        balance -= amount;
        transactionHistory.add(String.format(Locale.US, type + " $%.2f", amount));
    }

    public void transferIn(double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || !Double.isFinite(balance + amount)) {
            throw new IllegalArgumentException("Invalid transfer amount.");
        }
        balance += amount;
        transactionHistory.add(String.format(Locale.US, "Transfer: Received $%.2f", amount));
    }

    public ArrayList<String> getTransactionHistory() {
        return new ArrayList<>(transactionHistory);
    }

    public ArrayList<String> getTransactionHistoryByType(String type) {
        ArrayList<String> filteredHistory = new ArrayList<>();
        if (type == null) {
            return filteredHistory;
        }
        for (String transaction : transactionHistory) {
            if (transaction.startsWith(type + ":")) {
                filteredHistory.add(transaction);
            }
        }
        return filteredHistory;
    }

    public void removeTransactionById(int index) {
        transactionHistory.remove(index);
    }

    public void setThreshold(double threshold) {
        if (!Double.isFinite(threshold) || threshold < 0) {
            throw new IllegalArgumentException("Invalid threshold.");
        }
        this.threshold = threshold;
    }

    public double getThreshold() {
        return threshold;
    }

    public boolean checkIfBelowThreshold() {
        return threshold > 0 && balance < threshold;
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    public boolean isJoint() {
        return joint;
    }

    public void setJoint(boolean joint) {
        this.joint = joint;
    }

    public void setBalance(double balance) {
        if (!Double.isFinite(balance) || balance < 0) {
            throw new IllegalArgumentException("Invalid balance.");
        }
        this.balance = balance;
    }

    public SavingsGoal getSavingsGoal() {
        return savingsGoal;
    }
}