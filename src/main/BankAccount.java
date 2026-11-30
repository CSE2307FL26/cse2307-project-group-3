package main;

import java.util.ArrayList;

public class BankAccount {

    private double balance;
    private ArrayList<String> transactionHistory;
    private double threshold;
    private boolean frozen;

    public BankAccount() {
        this.balance = 0;
        this.transactionHistory = new ArrayList<String>();
        this.threshold = 0;
        this.frozen = false;
    }

    public void deposit(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException();
        }
        balance += amount;
        // Add to transactionHistory
        transactionHistory.add("Deposit: $" + amount);
    }

    public double getBalance() {
        return balance;
    }

    public void withdraw(double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || amount > balance || frozen) {
            throw new IllegalArgumentException();
        }
        balance -= amount;
        // Add to transactionHistory
        transactionHistory.add("Withdrawal: $" + amount);   
    }

    public ArrayList<String> getTransactionHistory() {
        return new ArrayList<String>(transactionHistory);
    }

    public void setThreshold(double threshold) {
        if (!Double.isFinite(threshold) || threshold < 0) {
            throw new IllegalArgumentException();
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

    public void freezeAccount() {
        this.frozen = true;
    }

    public void unfreezeAccount() {
        this.frozen = false;
    }
}
