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
        Customer loggedInCustomer = bank.authenticateCustomer("jdoe1001", "password123");

        assertEquals(customer, loggedInCustomer);
        assertNull(bank.authenticateCustomer("jdoe1001", "wrongPassword"));
        assertNull(bank.authenticateCustomer("wrongUsername", "password123"));
    }

    @Test
    public void testFindCustomerByUsername() {
        assertEquals(customer, bank.findCustomerByUsername("jdoe1001"));
        assertNull(bank.findCustomerByUsername("nonexistent"));
    }

    @Test
    public void testAdminAddsCustomer() {
        bank.authenticateAdminLogin("admin123");
        int numberOfCustomers = bank.getNumberOfCustomers();

        Customer newCustomer = bank.addCustomer("Jane Doe", "janedoe1002", "password456");

        assertNotNull(newCustomer);
        assertEquals(numberOfCustomers + 1, bank.getNumberOfCustomers());
        assertEquals(1, newCustomer.getNumberOfAccounts());
        assertEquals(newCustomer, bank.authenticateCustomer("janedoe1002", "password456"));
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
        assertEquals(90.0, account.getBalance());
    }

    @Test
    public void testInvalidFeeCollection() {
        account.deposit(100);
        bank.authenticateAdminLogin("admin123");

        assertFalse(bank.collectFees(accountNumber, -10));
        assertFalse(bank.collectFees(accountNumber, 150));
        assertFalse(bank.collectFees("9999", 10));
        assertEquals(100.0, account.getBalance());
    }

    @Test
    public void testInterestDeposit() {
        account.deposit(100);
        bank.authenticateAdminLogin("admin123");

        assertTrue(bank.depositInterest(accountNumber, 10));
        assertEquals(110.0, account.getBalance());
    }

    @Test
    public void testInvalidInterestDeposit() {
        account.deposit(100);
        bank.authenticateAdminLogin("admin123");

        assertFalse(bank.depositInterest(accountNumber, -10));
        assertFalse(bank.depositInterest("9999", 10));
        assertEquals(100.0, account.getBalance());
    }

    @Test
    public void testNonAdminCannotCollectFeesOrDepositInterest() {
        account.deposit(100);

        assertFalse(bank.collectFees(accountNumber, 10));
        assertFalse(bank.depositInterest(accountNumber, 10));
        assertEquals(100.0, account.getBalance());
    }

    @Test
    public void testAdminCannotPerformOperationsAfterLogout() {
        bank.authenticateAdminLogin("admin123");
        bank.logoutAdmin();
        account.deposit(100);

        assertFalse(bank.collectFees(accountNumber, 10));
        assertFalse(bank.depositInterest(accountNumber, 10));
        assertFalse(bank.setAccountFrozen(accountNumber, true));
        assertNull(bank.getCustomers());
        assertEquals(100.0, account.getBalance());
    }

    @Test
    public void testAdminCanFreezeAndUnfreezeAccount() {
        bank.authenticateAdminLogin("admin123");

        assertTrue(bank.setAccountFrozen(accountNumber, true));
        assertTrue(account.isFrozen());

        assertTrue(bank.setAccountFrozen(accountNumber, false));
        assertFalse(account.isFrozen());
    }

    @Test
    public void testNonAdminCannotFreezeOrUnfreezeAccount() {
        assertFalse(bank.setAccountFrozen(accountNumber, true));
        assertFalse(account.isFrozen());

        bank.authenticateAdminLogin("admin123");
        bank.setAccountFrozen(accountNumber, true);
        bank.logoutAdmin();

        assertFalse(bank.setAccountFrozen(accountNumber, false));
        assertTrue(account.isFrozen());
    }

    @Test
    public void testCannotCollectFeesFromFrozenAccount() {
        account.deposit(100);
        bank.authenticateAdminLogin("admin123");
        bank.setAccountFrozen(accountNumber, true);

        assertFalse(bank.collectFees(accountNumber, 10));
        assertEquals(100.0, account.getBalance());
    }

    @Test
    public void testDepositReferralBonusReturnsTrue() {
        bank.authenticateAdminLogin("admin123");
        Customer referrer = bank.addCustomer("Referrer", "referrer", "password");
        Customer newCustomer = bank.addCustomer("New Customer", "newcustomer", "password");

        int referralCode = referrer.getReferralCode();

        assertTrue(bank.depositReferralBonus(referralCode, newCustomer));
    }

    @Test
    public void testDepositReferralBonusDepositsCorrectAmount() {
        bank.authenticateAdminLogin("admin123");
        Customer referrer = bank.addCustomer("Referrer", "referrer", "password");
        Customer newCustomer = bank.addCustomer("New Customer", "newcustomer", "password");

        String referrerNumber = referrer.getAccountNumbers().iterator().next();
        String newNumber = newCustomer.getAccountNumbers().iterator().next();
        BankAccount referrerAccount = accountManager.getAccount(referrerNumber);
        BankAccount newAccount = accountManager.getAccount(newNumber);

        assertTrue(bank.depositReferralBonus(referrer.getReferralCode(), newCustomer));
        assertEquals(10.0, referrerAccount.getBalance());
        assertEquals(10.0, newAccount.getBalance());
        assertEquals(0.0, account.getBalance());
    }

    @Test
    public void testInvalidReferralCode() {
        bank.authenticateAdminLogin("admin123");
        Customer newCustomer = bank.addCustomer("New Customer", "newcustomer", "password");

        assertFalse(bank.depositReferralBonus(-1, newCustomer));

        String newNumber = newCustomer.getAccountNumbers().iterator().next();
        assertEquals(0.0, accountManager.getAccount(newNumber).getBalance());
    }

    @Test
    public void testCannotReferYourself() {
        bank.authenticateAdminLogin("admin123");
        Customer newCustomer = bank.addCustomer("New Customer", "newcustomer", "password");

        assertFalse(bank.depositReferralBonus(newCustomer.getReferralCode(), newCustomer));

        String newNumber = newCustomer.getAccountNumbers().iterator().next();
        assertEquals(0.0, accountManager.getAccount(newNumber).getBalance());
    }

    @Test
    public void testReverseDeposit() {
        bank.authenticateAdminLogin("admin123");
        account.deposit(100);
        account.deposit(50);

        assertTrue(bank.reverseTransaction(accountNumber, 0));
        assertEquals(50.0, account.getBalance());
        assertEquals(1, account.getTransactionHistory().size());
    }

    @Test
    public void testReverseWithdrawal() {
        bank.authenticateAdminLogin("admin123");
        account.deposit(100);
        account.withdraw(30);
        account.withdraw(20);

        assertTrue(bank.reverseTransaction(accountNumber, 1));
        assertEquals(80.0, account.getBalance());
        assertEquals(2, account.getTransactionHistory().size());
    }

    @Test
    public void testReverseInvalidTransaction() {
        bank.authenticateAdminLogin("admin123");
        account.deposit(100);

        assertFalse(bank.reverseTransaction(accountNumber, 5));
        assertEquals(100.0, account.getBalance());
    }

}