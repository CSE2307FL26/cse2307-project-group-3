package main;

import java.util.ArrayList;

public class BankAccount {

    private double balance;
    private final ArrayList<String> transactionHistory;
    private double threshold;
    private boolean frozen;
    private boolean joint;

    public BankAccount() {
        this.balance = 0;
        this.transactionHistory = new ArrayList<String>();
        this.threshold = 0;
        this.frozen = false;
        this.joint = false;
    }

    public void deposit(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException();
        }
        balance += amount;
        transactionHistory.add(String.format("Deposit: $%.2f", amount));
    }

    public double getBalance() {
        return balance;
    }

    public void withdraw(double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || amount > balance || frozen) {
            throw new IllegalArgumentException();
        }
        balance -= amount;
        transactionHistory.add(String.format("Withdrawal: $%.2f", amount));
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

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    public boolean isJoint() {
        return joint;
    }

    public void setJoint(boolean joint) {
        this.joint = joint;
    }
}