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

        String newAccountNumber = accountManager.createAdditionalAccount(customer);
        BankAccount newAccount = accountManager.getAccountForCustomer(customer, newAccountNumber);

        assertNotNull(newAccount);
        assertEquals(numberOfAccounts + 1, customer.getNumberOfAccounts());
        assertEquals(0.0, newAccount.getBalance());
        assertFalse(newAccount.isJoint());
    }

    @Test
    public void testAccountsHaveUniqueNumbers() {
        String newAccountNumber = accountManager.createAdditionalAccount(customer);

        assertNotEquals(accountNumber, newAccountNumber);
        assertNotEquals(otherAccountNumber, newAccountNumber);
    }

    @Test
    public void testRegisterExistingAccount() {
        BankAccount existingAccount = new BankAccount();

        accountManager.registerExistingAccount("9999", existingAccount);
        customer.addAccountNumber("9999");

        assertEquals(existingAccount,
                accountManager.getAccountForCustomer(customer, "9999"));
    }

    @Test
    public void testCannotCheckOtherCustomerBalance() {
        assertNull(accountManager.getAccountForCustomer(customer, otherAccountNumber));
        assertNull(accountManager.getAccountForCustomer(otherCustomer, accountNumber));
    }

    @Test
    public void testCloseEmptyAccount() {
        int numberOfAccounts = customer.getNumberOfAccounts();

        assertTrue(accountManager.closeAccount(customer, accountNumber));
        assertFalse(customer.ownsAccount(accountNumber));
        assertNull(accountManager.getAccount(accountNumber));
        assertEquals(numberOfAccounts - 1, customer.getNumberOfAccounts());
    }

    @Test
    public void testCannotCloseAccountWithMoney() {
        account.deposit(50);

        assertFalse(accountManager.closeAccount(customer, accountNumber));
        assertTrue(customer.ownsAccount(accountNumber));
        assertEquals(50.0, account.getBalance());
    }

    @Test
    public void testTransferMoney() {
        account.deposit(100);

        assertTrue(accountManager.transferMoney(
                customer, accountNumber, otherAccountNumber, 40));

        assertEquals(60.0, account.getBalance());
        assertEquals(40.0, otherAccount.getBalance());
    }

    @Test 
    public void testTransferTransactionHistory() {
        account.deposit(100);

        assertTrue(accountManager.transferMoney(customer, accountNumber, otherAccountNumber, 40));
        assertEquals(1, account.getTransactionHistoryByType("Transfer").size());
        assertEquals(1, otherAccount.getTransactionHistoryByType("Transfer").size());
        assertTrue(account.getTransactionHistoryByType("Withdrawal").isEmpty());
        assertTrue(otherAccount.getTransactionHistoryByType("Deposit").isEmpty());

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

        assertEquals(100.0, account.getBalance());
        assertEquals(0.0, otherAccount.getBalance());
    }

    @Test
    public void testCannotTransferFromAnotherCustomersAccount() {
        otherAccount.deposit(100);

        assertFalse(accountManager.transferMoney(
                customer, otherAccountNumber, accountNumber, 50));

        assertEquals(100.0, otherAccount.getBalance());
        assertEquals(0.0, account.getBalance());
    }

    @Test
    public void testFrozenAccountCannotTransferOut() {
        account.deposit(100);
        account.setFrozen(true);

        assertFalse(accountManager.transferMoney(
                customer, accountNumber, otherAccountNumber, 40));

        assertEquals(100.0, account.getBalance());
        assertEquals(0.0, otherAccount.getBalance());
    }

    @Test
    public void testFrozenAccountCanReceiveTransfer() {
        account.deposit(100);
        otherAccount.setFrozen(true);

        assertTrue(accountManager.transferMoney(
                customer, accountNumber, otherAccountNumber, 40));

        assertEquals(60.0, account.getBalance());
        assertEquals(40.0, otherAccount.getBalance());
    }

    @Test
    public void testCreateJointAccount() {
        String jointNumber = accountManager.createJointAccount(customer, otherCustomer);

        BankAccount firstAccount = accountManager.getAccountForCustomer(customer, jointNumber);
        BankAccount secondAccount = accountManager.getAccountForCustomer(otherCustomer, jointNumber);

        assertNotNull(firstAccount);
        assertNotNull(secondAccount);
        assertTrue(firstAccount.isJoint());
        assertTrue(customer.ownsAccount(jointNumber));
        assertTrue(otherCustomer.ownsAccount(jointNumber));

        firstAccount.deposit(100);
        assertEquals(100.0, secondAccount.getBalance());

        secondAccount.withdraw(30);
        assertEquals(70.0, firstAccount.getBalance());
    }

    @Test
    public void testCannotCreateInvalidJointAccount() {
        int numberOfAccounts = customer.getNumberOfAccounts();

        assertNull(accountManager.createJointAccount(customer, null));
        assertNull(accountManager.createJointAccount(customer, customer));
        assertEquals(numberOfAccounts, customer.getNumberOfAccounts());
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
        BankAccount backupAccount = accountManager.getAccount(backupNumber);

        account.deposit(100);
        backupAccount.deposit(200);
        accountManager.linkAccounts(customer, accountNumber, backupNumber);

        assertTrue(accountManager.withdrawWithBackup(customer, accountNumber, 150, false));
        assertEquals(0.0, account.getBalance());
        assertEquals(150.0, backupAccount.getBalance());
    }

    @Test
    public void testWithdrawalFailsWithInsufficientBackupFunds() {
        String backupNumber = accountManager.createAdditionalAccount(customer);
        BankAccount backupAccount = accountManager.getAccount(backupNumber);

        account.deposit(100);
        backupAccount.deposit(50);
        accountManager.linkAccounts(customer, accountNumber, backupNumber);

        assertFalse(accountManager.withdrawWithBackup(customer, accountNumber, 200, false));
        assertEquals(100.0, account.getBalance());
        assertEquals(50.0, backupAccount.getBalance());
    }

    @Test
    public void testTransferUsesBackupAccount() {
        String backupNumber = accountManager.createAdditionalAccount(customer);
        BankAccount backupAccount = accountManager.getAccount(backupNumber);

        account.deposit(100);
        backupAccount.deposit(200);
        accountManager.linkAccounts(customer, accountNumber, backupNumber);

        assertTrue(accountManager.transferMoney(
                customer, accountNumber, otherAccountNumber, 150));

        assertEquals(0.0, account.getBalance());
        assertEquals(150.0, backupAccount.getBalance());
        assertEquals(150.0, otherAccount.getBalance());
    }

    @Test
    public void testUSDtoEUR() {
        double result = accountManager.convertCurrency("USD", "EUR", 100.00);

        assertEquals(86.00, result, 0.001);
    }

    @Test
    public void testEURtoUSD() {
        double result = accountManager.convertCurrency("EUR", "USD", 86.00);

        assertEquals(100.00, result, 0.001);
    }

    @Test
    public void testSameCurrency() {
        double result = accountManager.convertCurrency("USD", "USD", 100.00);

        assertEquals(100.00, result, 0.001);
    }

    @Test
    public void testInvalidCurrency() {
        assertThrows(IllegalArgumentException.class, () -> {
            accountManager.convertCurrency("USD", "XYZ", 100.00);
        });
    }

    @Test
    public void testNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            accountManager.convertCurrency("USD", "EUR", -50.00);
        });
    }

    @Test
    public void testZeroAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            accountManager.convertCurrency("USD", "EUR", 0.00);
        });
    }

    @Test
    public void testInfiniteAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            accountManager.convertCurrency("USD", "EUR", Double.POSITIVE_INFINITY);
        });
    }
}