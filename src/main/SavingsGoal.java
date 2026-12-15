package main;

import java.util.ArrayList;

public class SavingsGoal {

    private static final int MILESTONE_INTERVAL = 25;
    private double amount;
    private int lastMilestone;

    public void setAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Savings goal must be positive.");
        }
        this.amount = amount;
        lastMilestone = 0;
    }

    public double getAmount() {
        return amount;
    }

    public double getProgress(double balance) {
        if (amount == 0) {
            return 0;
        }
        return balance / amount * 100;
    }

    public ArrayList<Integer> getNewMilestones(double balance) {
        ArrayList<Integer> milestones = new ArrayList<>();
        double progress = getProgress(balance);
        while (lastMilestone < 100 && progress >= lastMilestone + MILESTONE_INTERVAL) {
            lastMilestone += MILESTONE_INTERVAL;
            milestones.add(lastMilestone);
        }
        return milestones;
    }
}