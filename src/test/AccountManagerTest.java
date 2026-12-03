package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.AccountManager;
import main.BankAccount;
import main.Customer;

public class AccountManagerTest {

    private AccountManager accountManager;
    private Customer customer;
    private Customer otherCustomer;
    private BankAccount account;
    private BankAccount otherAccount;
    private String accountNumber;
    private String otherAccountNumber;

    @BeforeEach
    public void setup() {
        accountManager = new AccountManager();
        customer = new Customer("John Doe", "jdoe1001", "password123");
        otherCustomer = new Customer("Jane Doe", "janedoe1002", "password456");

        accountNumber = accountManager.createAdditionalAccount(customer);
        otherAccountNumber = accountManager.createAdditionalAccount(otherCustomer);

        account = accountManager.getAccountForCustomer(customer, accountNumber);
        otherAccount = accountManager.getAccountForCustomer(otherCustomer, otherAccountNumber);
    }

    @Test
    public void testCreateAdditionalAccount() {
        int numberOfAccounts = customer.getNumberOfAccounts();

        String newNumber = accountManager.createAdditionalAccount(customer);
        BankAccount newAccount = accountManager.getAccountForCustomer(customer, newNumber);

        assertNotNull(newAccount);
        assertEquals(numberOfAccounts + 1, customer.getNumberOfAccounts());
        assertEquals(0.0, newAccount.getBalance(), 0.001);
    }

    @Test
    public void testAccountsHaveUniqueNumbers() {
        String newNumber = accountManager.createAdditionalAccount(customer);

        assertNotEquals(accountNumber, newNumber);
        assertNotEquals(otherAccountNumber, newNumber);
    }

    @Test
    public void testRegisterExistingAccount() {
        BankAccount existingAccount = new BankAccount();

        accountManager.registerExistingAccount("9999", existingAccount);
        customer.addAccountNumber("9999");

        assertSame(existingAccount,
                accountManager.getAccountForCustomer(customer, "9999"));
    }

    @Test
    public void testCannotAccessAnotherCustomersAccount() {
        assertNull(accountManager.getAccountForCustomer(customer, otherAccountNumber));
        assertNull(accountManager.getAccountForCustomer(otherCustomer, accountNumber));
    }

    @Test
    public void testCloseEmptyAccount() {
        int numberOfAccounts = customer.getNumberOfAccounts();

        assertTrue(accountManager.closeAccount(customer, accountNumber));
        assertFalse(customer.ownsAccount(accountNumber));
        assertNull(accountManager.getAccountForCustomer(customer, accountNumber));
        assertEquals(numberOfAccounts - 1, customer.getNumberOfAccounts());
    }

    @Test
    public void testCannotCloseAccountWithMoney() {
        account.deposit(50);

        assertFalse(accountManager.closeAccount(customer, accountNumber));
        assertTrue(customer.ownsAccount(accountNumber));
        assertEquals(50.0, account.getBalance(), 0.001);
    }

    @Test
    public void testTransferMoney() {
        account.deposit(100);

        assertTrue(accountManager.transferMoney(
                customer, accountNumber, otherAccountNumber, 40));

        assertEquals(60.0, account.getBalance(), 0.001);
        assertEquals(40.0, otherAccount.getBalance(), 0.001);
    }

    @Test
    public void testInvalidTransfers() {
        account.deposit(100);

        assertFalse(accountManager.transferMoney(
                customer, accountNumber, otherAccountNumber, 150));
        assertFalse(accountManager.transferMoney(
                customer, accountNumber, otherAccountNumber, -10));
        assertFalse(accountManager.transferMoney(
                customer, accountNumber, "9999", 10));
        assertFalse(accountManager.transferMoney(
                customer, accountNumber, accountNumber, 10));

        assertEquals(100.0, account.getBalance(), 0.001);
        assertEquals(0.0, otherAccount.getBalance(), 0.001);
    }

    @Test
    public void testCannotTransferFromAnotherCustomersAccount() {
        otherAccount.deposit(100);

        assertFalse(accountManager.transferMoney(
                customer, otherAccountNumber, accountNumber, 50));

        assertEquals(100.0, otherAccount.getBalance(), 0.001);
        assertEquals(0.0, account.getBalance(), 0.001);
    }

    @Test
    public void testFrozenAccountCannotTransferOut() {
        account.deposit(100);
        account.freezeAccount();

        assertFalse(accountManager.transferMoney(
                customer, accountNumber, otherAccountNumber, 40));

        assertEquals(100.0, account.getBalance(), 0.001);
    }

    @Test
    public void testFrozenAccountCanReceiveTransfer() {
        account.deposit(100);
        otherAccount.freezeAccount();

        assertTrue(accountManager.transferMoney(
                customer, accountNumber, otherAccountNumber, 40));

        assertEquals(60.0, account.getBalance(), 0.001);
        assertEquals(40.0, otherAccount.getBalance(), 0.001);
    }

    @Test
    public void testUnfrozenAccountCanTransferOut() {
        account.deposit(100);
        account.freezeAccount();
        account.unfreezeAccount();

        assertTrue(accountManager.transferMoney(
                customer, accountNumber, otherAccountNumber, 40));

        assertEquals(60.0, account.getBalance(), 0.001);
    }

    @Test
    public void testJointAccountOwnersShareBalance() {
        String jointNumber = accountManager.createJointAccount(customer, otherCustomer);

        BankAccount first = accountManager.getAccountForCustomer(customer, jointNumber);
        BankAccount second = accountManager.getAccountForCustomer(otherCustomer, jointNumber);

        assertSame(first, second);

        first.deposit(100);
        second.withdraw(30);

        assertEquals(70.0, first.getBalance(), 0.001);
        assertEquals(70.0, second.getBalance(), 0.001);
    }

    @Test
    public void testLinkAccounts() {
        String backupNumber = accountManager.createAdditionalAccount(customer);

        assertTrue(accountManager.linkAccounts(customer, accountNumber, backupNumber));
        assertEquals(backupNumber, customer.getLinkedAccount(accountNumber));
    }

    @Test
    public void testCannotLinkInvalidAccount() {
        assertFalse(accountManager.linkAccounts(customer, accountNumber, otherAccountNumber));
        assertFalse(accountManager.linkAccounts(customer, accountNumber, accountNumber));
        assertFalse(accountManager.linkAccounts(customer, accountNumber, "9999"));

        assertNull(customer.getLinkedAccount(accountNumber));
    }

    @Test
    public void testWithdrawalUsesBackupAccount() {
        String backupNumber = accountManager.createAdditionalAccount(customer);
        BankAccount backup = accountManager.getAccountForCustomer(customer, backupNumber);

        account.deposit(100);
        backup.deposit(200);
        accountManager.linkAccounts(customer, accountNumber, backupNumber);

        assertTrue(accountManager.withdrawWithBackup(customer, accountNumber, 150));
        assertEquals(0.0, account.getBalance(), 0.001);
        assertEquals(150.0, backup.getBalance(), 0.001);
    }

    @Test
    public void testBackupNotUsedWhenUnnecessary() {
        String backupNumber = accountManager.createAdditionalAccount(customer);
        BankAccount backup = accountManager.getAccountForCustomer(customer, backupNumber);

        account.deposit(100);
        backup.deposit(200);
        accountManager.linkAccounts(customer, accountNumber, backupNumber);

        assertTrue(accountManager.withdrawWithBackup(customer, accountNumber, 50));
        assertEquals(50.0, account.getBalance(), 0.001);
        assertEquals(200.0, backup.getBalance(), 0.001);
    }

    @Test
    public void testWithdrawalFailsWithInsufficientBackupFunds() {
        String backupNumber = accountManager.createAdditionalAccount(customer);
        BankAccount backup = accountManager.getAccountForCustomer(customer, backupNumber);

        account.deposit(100);
        backup.deposit(50);
        accountManager.linkAccounts(customer, accountNumber, backupNumber);

        assertFalse(accountManager.withdrawWithBackup(customer, accountNumber, 200));
        assertEquals(100.0, account.getBalance(), 0.001);
        assertEquals(50.0, backup.getBalance(), 0.001);
    }

    @Test
    public void testTransferUsesLinkedJointAccount() {
        String jointNumber = accountManager.createJointAccount(customer, otherCustomer);
        BankAccount jointAccount = accountManager.getAccountForCustomer(customer, jointNumber);

        account.deposit(100);
        jointAccount.deposit(200);
        accountManager.linkAccounts(customer, accountNumber, jointNumber);

        assertTrue(accountManager.transferMoney(customer, accountNumber, otherAccountNumber, 150));
        assertEquals(0.0, account.getBalance(), 0.001);
        assertEquals(150.0, jointAccount.getBalance(), 0.001);
        assertEquals(150.0, otherAccount.getBalance(), 0.001);
    }
}