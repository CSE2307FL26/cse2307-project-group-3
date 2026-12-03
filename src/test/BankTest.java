package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Bank;
import main.BankAccount;
import main.AccountManager;
import main.Customer;

public class BankTest {

    private Bank bank;
    private AccountManager accountManager;
    private Customer customer;
    private BankAccount account;
    private String accountNumber;

    @BeforeEach
    public void setup() {
        bank = new Bank();
        accountManager = bank.getAccountManager();
        customer = new Customer("John Doe", "jdoe1001", "password123");

        bank.registerExistingCustomer(customer);
        accountNumber = accountManager.createAdditionalAccount(customer);
        account = accountManager.getAccountForCustomer(customer, accountNumber);
    }

    @Test
    public void testAdminLogin() {
        assertTrue(bank.authenticateAdminLogin("admin123"));
        assertFalse(bank.authenticateAdminLogin("wrongPassword"));
    }

    @Test
    public void testCustomerLogin() {
        assertSame(customer, bank.authenticateCustomer("jdoe1001", "password123"));
        assertNull(bank.authenticateCustomer("jdoe1001", "wrongPassword"));
        assertNull(bank.authenticateCustomer("wrongUsername", "password123"));
    }

    @Test
    public void testAdminAddsCustomer() {
        bank.authenticateAdminLogin("admin123");
        int numberOfCustomers = bank.getNumberOfCustomers();

        Customer newCustomer = bank.addCustomer(
                "Jane Doe", "janedoe1002", "password456");

        assertNotNull(newCustomer);
        assertEquals("Jane Doe", newCustomer.getCustomerName());
        assertEquals(1, newCustomer.getNumberOfAccounts());
        assertEquals(numberOfCustomers + 1, bank.getNumberOfCustomers());
    }

    @Test
    public void testNonAdminCannotAddCustomer() {
        int numberOfCustomers = bank.getNumberOfCustomers();

        assertNull(bank.addCustomer("Jane Doe", "janedoe1002", "password456"));
        assertEquals(numberOfCustomers, bank.getNumberOfCustomers());
    }

    @Test
    public void testCannotAddDuplicateUsername() {
        bank.authenticateAdminLogin("admin123");
        int numberOfCustomers = bank.getNumberOfCustomers();

        assertNull(bank.addCustomer("Another John", "jdoe1001", "password456"));
        assertEquals(numberOfCustomers, bank.getNumberOfCustomers());
    }

    @Test
    public void testNewCustomerCanLogin() {
        bank.authenticateAdminLogin("admin123");

        Customer newCustomer = bank.addCustomer(
                "Jane Doe", "janedoe1002", "password456");

        assertNotNull(newCustomer);
        assertSame(newCustomer,
                bank.authenticateCustomer("janedoe1002", "password456"));
    }

    @Test
    public void testAdminCanViewCustomers() {
        bank.authenticateAdminLogin("admin123");

        assertTrue(bank.getCustomers().contains(customer));
    }

    @Test
    public void testNonAdminCannotViewCustomers() {
        assertNull(bank.getCustomers());
    }

    @Test
    public void testFeeCollection() {
        account.deposit(100);
        bank.authenticateAdminLogin("admin123");

        assertTrue(bank.collectFees(accountNumber, 10));
        assertEquals(90.0, account.getBalance(), 0.001);
    }

    @Test
    public void testInvalidFeeCollection() {
        account.deposit(100);
        bank.authenticateAdminLogin("admin123");

        assertFalse(bank.collectFees(accountNumber, -10));
        assertFalse(bank.collectFees(accountNumber, 150));
        assertFalse(bank.collectFees("9999", 10));
        assertEquals(100.0, account.getBalance(), 0.001);
    }

    @Test
    public void testInterestDeposit() {
        account.deposit(100);
        bank.authenticateAdminLogin("admin123");

        assertTrue(bank.depositInterest(accountNumber, 10));
        assertEquals(110.0, account.getBalance(), 0.001);
    }

    @Test
    public void testInvalidInterestDeposit() {
        account.deposit(100);
        bank.authenticateAdminLogin("admin123");

        assertFalse(bank.depositInterest(accountNumber, -10));
        assertFalse(bank.depositInterest("9999", 10));
        assertEquals(100.0, account.getBalance(), 0.001);
    }

    @Test
    public void testNonAdminCannotCollectFeesOrInterest() {
        account.deposit(100);

        assertFalse(bank.collectFees(accountNumber, 10));
        assertFalse(bank.depositInterest(accountNumber, 10));
        assertEquals(100.0, account.getBalance(), 0.001);
    }

    @Test
    public void testAdminCannotPerformOperationsAfterLogout() {
        bank.authenticateAdminLogin("admin123");
        bank.logoutAdmin();
        account.deposit(100);

        assertFalse(bank.collectFees(accountNumber, 10));
        assertFalse(bank.depositInterest(accountNumber, 10));
        assertFalse(bank.freezeAccount(accountNumber));
        assertNull(bank.getCustomers());
        assertEquals(100.0, account.getBalance(), 0.001);
    }

    @Test
    public void testAdminCanFreezeAndUnfreezeAccount() {
        bank.authenticateAdminLogin("admin123");

        assertTrue(bank.freezeAccount(accountNumber));
        assertTrue(account.isFrozen());
        assertTrue(bank.unfreezeAccount(accountNumber));
        assertFalse(account.isFrozen());
    }

    @Test
    public void testNonAdminCannotFreezeOrUnfreezeAccount() {
        assertFalse(bank.freezeAccount(accountNumber));

        bank.authenticateAdminLogin("admin123");
        bank.freezeAccount(accountNumber);
        bank.logoutAdmin();

        assertFalse(bank.unfreezeAccount(accountNumber));
        assertTrue(account.isFrozen());
    }

    @Test
    public void testCannotCollectFeesFromFrozenAccount() {
        account.deposit(100);
        bank.authenticateAdminLogin("admin123");
        bank.freezeAccount(accountNumber);

        assertFalse(bank.collectFees(accountNumber, 10));
        assertEquals(100.0, account.getBalance(), 0.001);
    }

    @Test
    public void testCreateJointAccount() {
        Customer otherCustomer = new Customer(
                "Jane Doe", "janedoe1002", "password456");

        bank.registerExistingCustomer(otherCustomer);
        String jointNumber = bank.createJointAccount(customer, "janedoe1002");

        assertNotNull(jointNumber);
        assertTrue(customer.ownsAccount(jointNumber));
        assertTrue(otherCustomer.ownsAccount(jointNumber));
        assertTrue(bank.isJointAccount(jointNumber));
    }

    @Test
    public void testCannotCreateInvalidJointAccount() {
        int numberOfAccounts = customer.getNumberOfAccounts();

        assertNull(bank.createJointAccount(customer, "nonexistent"));
        assertNull(bank.createJointAccount(customer, "jdoe1001"));
        assertEquals(numberOfAccounts, customer.getNumberOfAccounts());
    }
}