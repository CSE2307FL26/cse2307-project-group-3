package main;

import java.util.ArrayList;

public class BankAccount {

    private double balance;
    private final ArrayList<String> transactionHistory;
    private double threshold;
    private boolean frozen;
    private boolean joint;
    private String currency;
    private double savingsGoal;

    public BankAccount() {
        this.balance = 0;
        this.transactionHistory = new ArrayList<String>();
        this.threshold = 0;
        this.frozen = false;
        this.joint = false;
        this.currency = "USD";
        this.savingsGoal = 0;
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

    public void transferOut(double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || amount > balance || frozen) {
            throw new IllegalArgumentException();
        }

        balance -= amount;
        transactionHistory.add(String.format("Transfer: Sent $%.2f", amount));
    }

    public void transferIn(double amount) {
        if (!Double.isFinite(amount) || amount <=0) {
            throw new IllegalArgumentException();
        }

        balance += amount;
        transactionHistory.add(String.format("Transfer: Received $%.2f", amount));
    }
    
    public ArrayList<String> getTransactionHistory() {
        return new ArrayList<String>(transactionHistory);
    }

    public ArrayList<String> getTransactionHistoryByType(String type) {
        ArrayList<String> filteredHistory = new ArrayList<String>();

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
    public String getCurrency() {
        return currency;
}
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void setSavingsGoal(double amount) {
        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException();
        }
        this.savingsGoal = amount;
    }

    public double getSavingsGoal() {
        return savingsGoal;
    }

    public double getSavingsProgress() {
        if (savingsGoal <= 0) {
            return 0;
        }
        return (balance / savingsGoal) * 100;
    }
}