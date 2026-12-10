package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;

import main.BankAccount;

public class BankAccountTest {

    private BankAccount account;

    @BeforeEach
    public void setup() {
        account = new BankAccount();
    }

    @Test
    public void testNewAccountHasZeroBalance() {
        assertEquals(0.0, account.getBalance());
    }

    @Test
    public void testDeposit() {
        account.deposit(50);

        assertEquals(50.0, account.getBalance());
    }

    @Test
    public void testInvalidDeposit() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(-50));
        assertThrows(IllegalArgumentException.class, () -> account.deposit(0));

        assertEquals(0.0, account.getBalance());
    }

    @Test
    public void testWithdrawal() {
        account.deposit(100);
        account.withdraw(30);

        assertEquals(70.0, account.getBalance());
    }

    @Test
    public void testInvalidWithdrawal() {
        account.deposit(100);

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(150));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(-30));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(0));

        assertEquals(100.0, account.getBalance());
    }

    @Test
    public void testNewAccountHasEmptyTransactionHistory() {
        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testDepositTransactionHistory() {
        account.deposit(50);

        assertEquals("Deposit: $50.00", account.getTransactionHistory().get(0));
    }

    @Test
    public void testWithdrawalTransactionHistory() {
        account.deposit(100);
        account.withdraw(25.5);

        assertEquals("Withdrawal: $25.50", account.getTransactionHistory().get(1));
    }

    @Test 
    public void testFilterDepositTransactions() {
        account.deposit(100);
        account.withdraw(30);
        account.deposit(50);

        ArrayList<String> deposits = account.getTransactionHistoryByType("Deposit");

        assertEquals(2, deposits.size());
        assertEquals("Deposit: $100.00", deposits.get(0));
        assertEquals("Deposit: $50.00", deposits.get(1));
    }

    @Test 
    public void testFilterWithdrawalTransactions() {
        account.deposit(100);
        account.withdraw(30);
        account.deposit(50);
        account.withdraw(20);

        ArrayList<String> withdrawals = account.getTransactionHistoryByType("Withdrawal");

        assertEquals(2, withdrawals.size());
        assertEquals("Withdrawal: $30.00", withdrawals.get(0));
        assertEquals("Withdrawal: $20.00", withdrawals.get(1));
    }
    
    @Test
    public void testSetThreshold() {
        account.setThreshold(50);

        assertEquals(50.0, account.getThreshold());
    }

    @Test
    public void testCannotSetNegativeThreshold() {
        assertThrows(IllegalArgumentException.class, () -> account.setThreshold(-50));
    }

    @Test
    public void testCheckIfBelowThreshold() {
        account.deposit(100);
        account.setThreshold(50);

        assertFalse(account.checkIfBelowThreshold());

        account.withdraw(60);

        assertTrue(account.checkIfBelowThreshold());
    }

    @Test
    public void testZeroThresholdDisablesWarning() {
        account.setThreshold(0);

        assertFalse(account.checkIfBelowThreshold());
    }

    @Test
    public void testNewAccountStatus() {
        assertFalse(account.isFrozen());
        assertFalse(account.isJoint());
    }

    @Test
    public void testFrozenAccountCannotWithdraw() {
        account.deposit(100);
        account.setFrozen(true);

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(30));
        assertEquals(100.0, account.getBalance());
    }

    @Test
    public void testFrozenAccountCanDeposit() {
        account.setFrozen(true);
        account.deposit(100);

        assertEquals(100.0, account.getBalance());
        assertTrue(account.isFrozen());
    }

    @Test
    public void testUnfrozenAccountCanWithdraw() {
        account.deposit(100);
        account.setFrozen(true);
        account.setFrozen(false);
        account.withdraw(30);

        assertFalse(account.isFrozen());
        assertEquals(70.0, account.getBalance());
    }

    @Test
    public void testCheckSavingsGoal() {
        account.setSavingsGoal(1000.0);
        account.setBalance(500.0);

        assertEquals(1000.0, account.getSavingsGoal());
        assertEquals(500.0, account.getBalance());

        account.setBalance(1500.0);
    }

    @Test
    public void testSavingsProgress() {
        account.setSavingsGoal(1000.0);
        account.setBalance(250.0);

        assertEquals(25.0, account.getSavingsProgress(), 0.01);

        account.setBalance(500.0);
        assertEquals(50.0, account.getSavingsProgress(), 0.01);

        account.setBalance(1000.0);
        assertEquals(100.0, account.getSavingsProgress(), 0.01);

        account.setBalance(1500.0);
        assertEquals(150.0, account.getSavingsProgress(), 0.01);
    }

    @Test
    public void testSetSavingsGoalWithInvalidAmount() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            account.setSavingsGoal(-100.0);
        });

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            account.setSavingsGoal(Double.NaN);
        });

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            account.setSavingsGoal(Double.POSITIVE_INFINITY);
        });
    }

    @Test
    public void testSavingsProgressWithNoGoal() {
        account.setBalance(500.0);
        assertEquals(0.0, account.getSavingsProgress(), 0.01);
    }

}