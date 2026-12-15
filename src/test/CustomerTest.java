package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Customer;

public class CustomerTest {

    private Customer customer;

    @BeforeEach
    public void setup() {
        customer = new Customer("John Doe", "jdoe1001", "password123");
    }

    @Test
    public void testCustomerInformation() {
        assertEquals("John Doe", customer.getCustomerName());
        assertEquals("jdoe1001", customer.getUsername());
    }

    @Test
    public void testAddAccount() {
        int numberOfAccounts = customer.getNumberOfAccounts();

        customer.addAccountNumber("1001");

        assertTrue(customer.ownsAccount("1001"));
        assertEquals(numberOfAccounts + 1, customer.getNumberOfAccounts());
    }

    @Test
    public void testRemoveAccount() {
        customer.addAccountNumber("1001");
        int numberOfAccounts = customer.getNumberOfAccounts();

        customer.removeAccountNumber("1001");

        assertFalse(customer.ownsAccount("1001"));
        assertEquals(numberOfAccounts - 1, customer.getNumberOfAccounts());
    }

    @Test
    public void testGetAccountNumbers() {
        customer.addAccountNumber("1001");
        customer.addAccountNumber("1002");

        assertTrue(customer.getAccountNumbers().contains("1001"));
        assertTrue(customer.getAccountNumbers().contains("1002"));
    }

    @Test
    public void testCorrectLogin() {
        assertTrue(customer.authenticate("jdoe1001", "password123"));
    }

    @Test
    public void testIncorrectLogin() {
        assertFalse(customer.authenticate("jdoe1001", "wrongPassword"));
        assertFalse(customer.authenticate("wrongUsername", "password123"));
    }

    @Test
    public void testLinkedAccount() {
        customer.linkAccount("1001", "1002");

        assertEquals("1002", customer.getLinkedAccount("1001"));
    }

    @Test
    public void testAccountWithoutBackup() {
        assertNull(customer.getLinkedAccount("1001"));
    }

    @Test
    public void testChangePassword() {
        assertTrue(customer.changePassword("password123", "newPassword123"));
        assertTrue(customer.authenticate("jdoe1001", "newPassword123"));
        assertFalse(customer.authenticate("jdoe1001", "password123"));
    }

    @Test
    public void testCannotChangePasswordWithIncorrectPassword() {
        assertFalse(customer.changePassword("wrongPassword", "newPassword123"));
        assertTrue(customer.authenticate("jdoe1001", "password123"));
        assertFalse(customer.authenticate("jdoe1001", "newPassword123"));
    }

    @Test
    public void testNewPasswordCannotBeBlank() {
        assertFalse(customer.changePassword("password123", ""));
        assertFalse(customer.changePassword("password123", "   "));
        assertTrue(customer.authenticate("jdoe1001", "password123"));
    }
}