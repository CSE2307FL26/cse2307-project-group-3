package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import main.Bank;
import main.BankAccount;
import main.Customer;

public class BankTest {

    @Test
    public void testCloseEmptyAccount() {
        Bank bank = new Bank();
        Customer customer = new Customer("John Doe", "jdoe1001", "password123");
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);
        customer.addAccountNumber("1001");

        assertTrue(bank.closeAccount(customer, "1001"));
        assertFalse(customer.ownsAccount("1001"));
    }

    @Test
    public void testCannotCloseAccountWithMoney() {
        Bank bank = new Bank();
        Customer customer = new Customer("John Doe", "jdoe1001", "password123");
        BankAccount account = new BankAccount();

        account.deposit(50);
        bank.registerExistingAccount("1001", account);
        customer.addAccountNumber("1001");

        assertFalse(bank.closeAccount(customer, "1001"));
    }

    @Test
    public void testTransferMoney() {
        Bank bank = new Bank();
        Customer customer = new Customer("John Doe", "jdoe1001", "password123");
        BankAccount sender = new BankAccount();
        BankAccount receiver = new BankAccount();

        bank.registerExistingAccount("1001", sender);
        bank.registerExistingAccount("1002", receiver);
        customer.addAccountNumber("1001");
        customer.addAccountNumber("1002");
        sender.deposit(100);

        assertTrue(bank.transferMoney(customer, "1001", "1002", 50));
        assertEquals(50, sender.getBalance(), 0.01);
        assertEquals(50, receiver.getBalance(), 0.01);
    }

    @Test
    public void testTransferFailsWithInsufficientFunds() {
        Bank bank = new Bank();
        Customer customer = new Customer("John Doe", "jdoe1001", "password123");
        BankAccount sender = new BankAccount();
        BankAccount receiver = new BankAccount();

        bank.registerExistingAccount("1001", sender);
        bank.registerExistingAccount("1002", receiver);
        customer.addAccountNumber("1001");
        customer.addAccountNumber("1002");
        sender.deposit(100);

        assertFalse(bank.transferMoney(customer, "1001", "1002", 150));
        assertEquals(100, sender.getBalance(), 0.01);
        assertEquals(0, receiver.getBalance(), 0.01);
    }

    @Test
    public void testTransferFailsWithNegativeAmount() {
        Bank bank = new Bank();
        Customer customer = new Customer("John Doe", "jdoe1001", "password123");
        BankAccount sender = new BankAccount();
        BankAccount receiver = new BankAccount();

        bank.registerExistingAccount("1001", sender);
        bank.registerExistingAccount("1002", receiver);
        customer.addAccountNumber("1001");
        customer.addAccountNumber("1002");
        sender.deposit(100);

        assertFalse(bank.transferMoney(customer, "1001", "1002", -50));
    }

    @Test
    public void testTransferFailsWithNonexistentReceiver() {
        Bank bank = new Bank();
        Customer customer = new Customer("John Doe", "jdoe1001", "password123");
        BankAccount sender = new BankAccount();

        bank.registerExistingAccount("1001", sender);
        customer.addAccountNumber("1001");
        sender.deposit(100);

        assertFalse(bank.transferMoney(customer, "1001", "9999", 50));
    }

    @Test
    public void testTransferFailsWithSameAccount() {
        Bank bank = new Bank();
        Customer customer = new Customer("John Doe", "jdoe1001", "password123");
        BankAccount sender = new BankAccount();

        bank.registerExistingAccount("1001", sender);
        customer.addAccountNumber("1001");
        sender.deposit(100);

        assertFalse(bank.transferMoney(customer, "1001", "1001", 50));
    }

    @Test
    public void testCreateAdditionalAccount() {
        Bank bank = new Bank();
        Customer customer = new Customer("John Doe", "jdoe1001", "password123");

        String accountNumber = bank.createAdditionalAccount(customer);
        BankAccount account = bank.getAccountForCustomer(customer, accountNumber);

        assertNotNull(account);
        assertEquals(1, customer.getNumberOfAccounts());
        assertEquals(0, account.getBalance(), 0.01);
    }

    @Test
    public void testAdditionalAccountsHaveUniqueNumbers() {
        Bank bank = new Bank();
        Customer customer = new Customer("John Doe", "jdoe1001", "password123");

        String firstAccountNumber = bank.createAdditionalAccount(customer);
        String secondAccountNumber = bank.createAdditionalAccount(customer);

        assertNotEquals(firstAccountNumber, secondAccountNumber);
    }

    @Test
    public void testAdminLogin() {
        Bank bank = new Bank();

        assertTrue(bank.authenticateAdminLogin("admin123"));
        assertFalse(bank.authenticateAdminLogin("wrongpassword"));
    }

    @Test
    public void testFeeCollection() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);
        account.deposit(50);
        bank.authenticateAdminLogin("admin123");

        assertTrue(bank.collectFees("1001", 10));
        assertEquals(40, account.getBalance(), 0.01);
    }

    @Test
    public void testInvalidFeeCollection() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);
        account.deposit(50);
        bank.authenticateAdminLogin("admin123");

        assertFalse(bank.collectFees("1001", -10));
        assertFalse(bank.collectFees("1001", 100));
        assertEquals(50, account.getBalance(), 0.01);
    }

    @Test
    public void testFeeCollectionWithoutAdminLogin() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);
        account.deposit(50);

        assertFalse(bank.collectFees("1001", 10));
        assertEquals(50, account.getBalance(), 0.01);
    }

    @Test
    public void testInterestDeposit() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);
        account.deposit(50);
        bank.authenticateAdminLogin("admin123");

        assertTrue(bank.depositInterest("1001", 10));
        assertEquals(60, account.getBalance(), 0.01);
    }

    @Test
    public void testInvalidInterestDeposit() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);
        account.deposit(50);
        bank.authenticateAdminLogin("admin123");

        assertFalse(bank.depositInterest("1001", -5));
        assertEquals(50, account.getBalance(), 0.01);
    }

    @Test
    public void testAdminCannotCollectFeesAfterLogout() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);
        account.deposit(50);

        bank.authenticateAdminLogin("admin123");
        bank.logoutAdmin();

        assertFalse(bank.collectFees("1001", 10));
        assertEquals(50, account.getBalance(), 0.01);
    }

    @Test
    public void testAdminAddsNewCustomer() {
        Bank bank = new Bank();
        bank.authenticateAdminLogin("admin123");

        Customer customer = bank.addCustomer("John Doe", "jdoe1001", "password123");

        assertNotNull(customer);
        assertEquals("John Doe", customer.getCustomerName());
        assertEquals(1, customer.getNumberOfAccounts());
        assertEquals(1, bank.getNumberOfCustomers());
    }

    @Test
    public void testNonAdminCannotAddNewCustomer() {
        Bank bank = new Bank();

        assertNull(bank.addCustomer("John Doe", "jdoe1001", "password123"));
    }

    @Test
    public void testAdminCanViewCustomers() {
        Bank bank = new Bank();
        bank.authenticateAdminLogin("admin123");

        Customer customer = bank.addCustomer("John Doe", "jdoe1001", "password123");

        assertTrue(bank.getCustomers().contains(customer));
    }

    @Test
    public void testNonAdminCannotViewCustomers() {
        Bank bank = new Bank();

        assertNull(bank.getCustomers());
    }

    @Test
    public void testBankAuthenticatesRegisteredCustomer() {
        Bank bank = new Bank();
        Customer customer = new Customer("John Doe", "jdoe1001", "password123");

        bank.registerExistingCustomer(customer);

        assertSame(customer, bank.authenticateCustomer("jdoe1001", "password123"));
        assertNull(bank.authenticateCustomer("jdoe1001", "wrongpassword"));
    }

    @Test
    public void testCannotAddCustomerWithDuplicateUsername() {
        Bank bank = new Bank();
        bank.authenticateAdminLogin("admin123");

        assertNotNull(bank.addCustomer("John Doe", "jdoe1001", "password123"));
        assertNull(bank.addCustomer("John Doe", "jdoe1001", "differentpassword"));
        assertEquals(1, bank.getNumberOfCustomers());
    }

    @Test
    public void testNewCustomerCanLogin() {
        Bank bank = new Bank();
        bank.authenticateAdminLogin("admin123");

        Customer customer = bank.addCustomer("John Doe", "jdoe1001", "password123");

        assertSame(customer, bank.authenticateCustomer("jdoe1001", "password123"));
    }

    @Test
    public void testCustomerCannotAccessAnotherCustomersAccount() {
        Bank bank = new Bank();

        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        Customer jane = new Customer("Jane Doe", "jdoe1002", "password123");

        String accountNumber = bank.createAdditionalAccount(jane);

        assertNull(bank.getAccountForCustomer(john, accountNumber));
    }

    @Test
    public void testTransferToAnotherCustomer() {
        Bank bank = new Bank();

        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        Customer jane = new Customer("Jane Doe", "janedoe1002", "password456");

        String johnAccount = bank.createAdditionalAccount(john);
        String janeAccount = bank.createAdditionalAccount(jane);

        BankAccount sender = bank.getAccountForCustomer(john, johnAccount);
        BankAccount receiver = bank.getAccountForCustomer(jane, janeAccount);

        sender.deposit(100);

        assertTrue(bank.transferMoney(john, johnAccount, janeAccount, 40));
        assertEquals(60, sender.getBalance(), 0.01);
        assertEquals(40, receiver.getBalance(), 0.01);
    }

    @Test
    public void testCannotTransferFromAnotherCustomersAccount() {
        Bank bank = new Bank();

        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        Customer jane = new Customer("Jane Doe", "janedoe1002", "password456");

        String johnAccount = bank.createAdditionalAccount(john);
        String janeAccount = bank.createAdditionalAccount(jane);

        BankAccount johnBankAccount = bank.getAccountForCustomer(john, johnAccount);

        johnBankAccount.deposit(100);

        assertFalse(bank.transferMoney(jane, johnAccount, janeAccount, 40));
        assertEquals(100, johnBankAccount.getBalance(), 0.01);
    }

    @Test
    public void testAdminCanFreezeCustomerAccount() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);
        bank.authenticateAdminLogin("admin123");

        assertTrue(bank.freezeAccount("1001"));
        assertTrue(account.isFrozen());
    }

    @Test
    public void testFrozenAccountsCantTransferOut() {
        Bank bank = new Bank();

        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        Customer jane = new Customer("Jane Doe", "janedoe1002", "password456");

        String johnAccount = bank.createAdditionalAccount(john);
        String janeAccount = bank.createAdditionalAccount(jane);

        BankAccount sender = bank.getAccountForCustomer(john, johnAccount);
        BankAccount receiver = bank.getAccountForCustomer(jane, janeAccount);

        sender.deposit(100);

        bank.authenticateAdminLogin("admin123");
        bank.freezeAccount(johnAccount);

        assertFalse(bank.transferMoney(john, johnAccount, janeAccount, 40));
        assertEquals(100, sender.getBalance(), 0.01);
        assertEquals(0, receiver.getBalance(), 0.01);
    }

    @Test
    public void testFrozenAccountsCanTransferIn() {
        Bank bank = new Bank();

        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        Customer jane = new Customer("Jane Doe", "janedoe1002", "password456");

        String johnAccount = bank.createAdditionalAccount(john);
        String janeAccount = bank.createAdditionalAccount(jane);

        BankAccount sender = bank.getAccountForCustomer(john, johnAccount);
        BankAccount receiver = bank.getAccountForCustomer(jane, janeAccount);

        sender.deposit(100);

        bank.authenticateAdminLogin("admin123");
        bank.freezeAccount(janeAccount);

        assertTrue(bank.transferMoney(john, johnAccount, janeAccount, 40));
        assertEquals(60, sender.getBalance(), 0.01);
        assertEquals(40, receiver.getBalance(), 0.01);
    }

    @Test
    public void testFrozenAccountsCantWithdraw() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);
        account.deposit(100);

        bank.authenticateAdminLogin("admin123");
        bank.freezeAccount("1001");

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(40));
        assertEquals(100, account.getBalance(), 0.01);
    }

    @Test
    public void testFrozenAccountsCanDeposit() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);

        bank.authenticateAdminLogin("admin123");
        bank.freezeAccount("1001");

        account.deposit(100);

        assertEquals(100, account.getBalance(), 0.01);
        assertTrue(account.isFrozen());
    }

    @Test
    public void testNonAdminCannotFreezeAccount() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);

        assertFalse(bank.freezeAccount("1001"));
        assertFalse(account.isFrozen());
    }

    @Test
    public void testAdminCanUnfreezeCustomerAccount() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);
        bank.authenticateAdminLogin("admin123");

        assertTrue(bank.freezeAccount("1001"));
        assertTrue(account.isFrozen());

        assertTrue(bank.unfreezeAccount("1001"));
        assertFalse(account.isFrozen());
    }

    @Test
    public void testUnfrozenAccountsCanTransferOut() {
        Bank bank = new Bank();

        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        Customer jane = new Customer("Jane Doe", "janedoe1002", "password456");

        String johnAccount = bank.createAdditionalAccount(john);
        String janeAccount = bank.createAdditionalAccount(jane);

        BankAccount sender = bank.getAccountForCustomer(john, johnAccount);
        BankAccount receiver = bank.getAccountForCustomer(jane, janeAccount);

        sender.deposit(100);

        bank.authenticateAdminLogin("admin123");

        assertTrue(bank.freezeAccount(johnAccount));
        assertFalse(bank.transferMoney(john, johnAccount, janeAccount, 40));
        assertTrue(bank.unfreezeAccount(johnAccount));
        assertTrue(bank.transferMoney(john, johnAccount, janeAccount, 40));
        assertEquals(60, sender.getBalance(), 0.01);
        assertEquals(40, receiver.getBalance(), 0.01);
    }

    @Test
    public void testUnfrozenAccountsCanWithdraw() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);
        account.deposit(100);

        bank.authenticateAdminLogin("admin123");

        assertTrue(bank.freezeAccount("1001"));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(30));
        assertTrue(bank.unfreezeAccount("1001"));

        account.withdraw(30);

        assertEquals(70, account.getBalance(), 0.01);
    }

    @Test
    public void testNonAdminCannotUnfreezeAccount() {
        Bank bank = new Bank();
        BankAccount account = new BankAccount();

        bank.registerExistingAccount("1001", account);

        bank.authenticateAdminLogin("admin123");
        assertTrue(bank.freezeAccount("1001"));

        bank.logoutAdmin();

        assertFalse(bank.unfreezeAccount("1001"));
        assertTrue(account.isFrozen());
    }

    @Test
    public void testCreateJointAccount() {
        Bank bank = new Bank();

        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        Customer jane = new Customer("Jane Doe", "janedoe1002", "password456");

        bank.registerExistingCustomer(john);
        bank.registerExistingCustomer(jane);

        String accountNumber =
                bank.createJointAccount(john, "janedoe1002");

        assertNotNull(accountNumber);
        assertTrue(john.ownsAccount(accountNumber));
        assertTrue(jane.ownsAccount(accountNumber));
        assertTrue(bank.isJointAccount(accountNumber));

        BankAccount account = bank.getAccountForCustomer(john, accountNumber);

        assertNotNull(account);
        assertEquals(0.0, account.getBalance(), 0.001);
    }

    @Test
    public void testJointAccountOwnersShareSameAccount() {
        Bank bank = new Bank();

        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        Customer jane = new Customer("Jane Doe", "janedoe1002", "password456");

        bank.registerExistingCustomer(john);
        bank.registerExistingCustomer(jane);

        String accountNumber = bank.createJointAccount(john, "janedoe1002");

        BankAccount johnAccount = bank.getAccountForCustomer(john, accountNumber);
        BankAccount janeAccount = bank.getAccountForCustomer(jane, accountNumber);

        assertNotNull(johnAccount);
        assertSame(johnAccount, janeAccount);
    }

    @Test
    public void testJointAccountOwnersShareBalance() {
        Bank bank = new Bank();

        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        Customer jane = new Customer("Jane Doe", "janedoe1002", "password456");

        bank.registerExistingCustomer(john);
        bank.registerExistingCustomer(jane);

        String accountNumber = bank.createJointAccount(john, "janedoe1002");

        BankAccount johnAccount = bank.getAccountForCustomer(john, accountNumber);
        BankAccount janeAccount = bank.getAccountForCustomer(jane, accountNumber);

        johnAccount.deposit(100);
        assertEquals(100.0, janeAccount.getBalance(), 0.001);

        janeAccount.deposit(50);
        assertEquals(150.0, johnAccount.getBalance(), 0.001);

        janeAccount.withdraw(30);
        assertEquals(120.0, johnAccount.getBalance(), 0.001);

        johnAccount.withdraw(20);
        assertEquals(100.0, janeAccount.getBalance(), 0.001);
    }

    @Test
    public void testCannotCreateJointAccountWithNonexistentCustomer() {
        Bank bank = new Bank();

        Customer john = new Customer("John Doe", "jdoe1001", "password123");

        bank.registerExistingCustomer(john);

        int numberOfAccounts = john.getNumberOfAccounts();
        String accountNumber = bank.createJointAccount(john, "invalidUsername");

        assertNull(accountNumber);
        assertEquals(numberOfAccounts, john.getNumberOfAccounts());
    }

    @Test
    public void testLinkAccounts() {
        Bank bank = new Bank();
        Customer customer = new Customer("John Doe", "jdoe1001", "password123");

        String accountNumber = bank.createAdditionalAccount(customer);
        String backupNumber = bank.createAdditionalAccount(customer);

        assertTrue(bank.linkAccounts(customer, accountNumber, backupNumber));
        assertEquals(backupNumber, customer.getLinkedAccount(accountNumber));
    }

    @Test
    public void testCannotLinkAnotherCustomersAccount() {
        Bank bank = new Bank();
        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        Customer jane = new Customer("Jane Doe", "janedoe1002", "password456");

        String johnAccount = bank.createAdditionalAccount(john);
        String janeAccount = bank.createAdditionalAccount(jane);

        assertFalse(bank.linkAccounts(john, johnAccount, janeAccount));
        assertNull(john.getLinkedAccount(johnAccount));
    }

    @Test
    public void testJointAccountCanBeUsedAsBackup() {
        Bank bank = new Bank();
        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        Customer jane = new Customer("Jane Doe", "janedoe1002", "password456");

        bank.registerExistingCustomer(john);
        bank.registerExistingCustomer(jane);

        String personalNumber = bank.createAdditionalAccount(john);
        String jointNumber = bank.createJointAccount(john, "janedoe1002");
        BankAccount personal = bank.getAccountForCustomer(john, personalNumber);
        BankAccount joint = bank.getAccountForCustomer(john, jointNumber);

        personal.deposit(100);
        joint.deposit(200);

        assertTrue(bank.linkAccounts(john, personalNumber, jointNumber));
        assertTrue(bank.withdrawWithBackup(john, personalNumber, 150));
        assertEquals(0.0, personal.getBalance(), 0.001);
        assertEquals(150.0, joint.getBalance(), 0.001);
        assertEquals(150.0, bank.getAccountForCustomer(jane, jointNumber).getBalance(), 0.001);
    }
}