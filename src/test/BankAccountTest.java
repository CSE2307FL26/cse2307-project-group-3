package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
}