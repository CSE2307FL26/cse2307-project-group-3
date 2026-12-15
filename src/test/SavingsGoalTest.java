package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.BankAccount;
import main.SavingsGoal;

public class SavingsGoalTest {

    private BankAccount account;
    private SavingsGoal goal;

    @BeforeEach
    public void setup() {
        account = new BankAccount();
        goal = account.getSavingsGoal();
    }

    @Test
    public void testCheckSavingsGoal() {
        goal.setAmount(1000.0);
        account.setBalance(500.0);

        assertEquals(1000.0, goal.getAmount());
        assertEquals(500.0, account.getBalance());

        account.setBalance(1500.0);

        assertEquals(1000.0, goal.getAmount());
        assertEquals(1500.0, account.getBalance());
    }

    @Test
    public void testSavingsProgress() {
        goal.setAmount(1000.0);
        account.setBalance(250.0);

        assertEquals(25.0, goal.getProgress(account.getBalance()), 0.01);

        account.setBalance(500.0);
        assertEquals(50.0, goal.getProgress(account.getBalance()), 0.01);

        account.setBalance(1000.0);
        assertEquals(100.0, goal.getProgress(account.getBalance()), 0.01);

        account.setBalance(1500.0);
        assertEquals(150.0, goal.getProgress(account.getBalance()), 0.01);
    }

    @Test
    public void testSetSavingsGoalWithInvalidAmount() {
        assertThrows(IllegalArgumentException.class, () -> goal.setAmount(-100.0));
        assertThrows(IllegalArgumentException.class, () -> goal.setAmount(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> goal.setAmount(Double.POSITIVE_INFINITY));
    }

    @Test
    public void testSavingsProgressWithNoGoal() {
        account.setBalance(500.0);

        assertEquals(0.0, goal.getProgress(account.getBalance()), 0.01);
    }
}