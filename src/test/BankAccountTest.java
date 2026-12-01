package test;

import main.BankAccount;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class BankAccountTest {

    @Test
    public void testDeposit() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(50);
        assertEquals(50, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testInvalidDeposit() {
        BankAccount testAccount = new BankAccount();
        try {
            testAccount.deposit(-50);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testWithdrawalDecreasesBalance() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(100);
        testAccount.withdraw(30);
        assertEquals(70.0, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testWithdrawalLargerThanBalanceFails() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(100.0);
        try {
            testAccount.withdraw(150.0);
            fail();
        } catch (IllegalArgumentException e) {
            // do nothing, test passes
        }
    }

    @Test
    public void testNegativeWithdrawalFails() {
        BankAccount testAccount = new BankAccount();
        try {
            testAccount.withdraw(-50);
            fail();
        } catch (IllegalArgumentException e) {
            // do nothing, test passes
        }
    }
    
    @Test
    public void testCheckEmptyAccountBalance() {
        BankAccount account = new BankAccount();
        assertEquals(0.0, account.getBalance(), 0.01);
    }

    @Test 
    public void testNewAccountHasEmptyTransactionHistory() {
        BankAccount account = new BankAccount();

        assertEquals(0, account.getTransactionHistory().size());
    }

    @Test 
    public void testDepositInTransactionHistory() {
        BankAccount account = new BankAccount();

        account.deposit(100);

        assertEquals("Deposit: $100.0", account.getTransactionHistory().get(0));
    }

    @Test
    public void testWithdrawalInTransactionHistory() {
        BankAccount account = new BankAccount();
        
        account.deposit(100);
        account.withdraw(20);

        assertEquals("Withdrawal: $20.0", account.getTransactionHistory().get(1));

    }

    @Test
    public void testSetAndGetThreshold() {
        BankAccount account = new BankAccount();
        account.setThreshold(50.00);
        assertEquals(50.0, account.getThreshold(), 0.01);
    }

    @Test
    public void testThresholdCannotBeNegative() {
        BankAccount account = new BankAccount();
        try {
            account.setThreshold(-10.00);
            fail();
        } catch (IllegalArgumentException e) {
            // do nothing, test passes
        }
    }

    @Test
    public void testCheckIfBelowThreshold() {
        BankAccount account = new BankAccount();
        account.setThreshold(50.00);
        account.deposit(30.00);
        assertEquals(true, account.checkIfBelowThreshold());
    }

    @Test
    public void testNewAccountIsNotFrozen() {
        BankAccount account = new BankAccount();

        assertFalse(account.isFrozen());
    }
}
