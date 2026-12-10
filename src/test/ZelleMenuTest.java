
package test;

import main.Bank;
import main.BankAccount;
import main.AccountManager;
import main.Customer;
import main.ZelleMenu;
import main.ZelleService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Assertions;

import java.util.Scanner;

public class ZelleMenuTest {

    private Bank bank;
    private AccountManager accountManager;
    private Customer sender;
    private Customer receiver;
    private BankAccount senderAccount;
    private BankAccount receiverAccount;
    private ZelleMenu zelleMenu;

    @BeforeEach
    public void setUp() {
        bank = new Bank();
        accountManager = bank.getAccountManager();

        sender = new Customer("John Doe", "jdoe", "password");
        receiver = new Customer("Jane Doe", "janedoe", "password");

        bank.registerExistingCustomer(sender);
        bank.registerExistingCustomer(receiver);

        senderAccount = new BankAccount();
        receiverAccount = new BankAccount();

        senderAccount.setCurrency("USD");
        receiverAccount.setCurrency("USD");
        senderAccount.deposit(100.00);

        accountManager.registerExistingAccount("1001", senderAccount);
        accountManager.registerExistingAccount("1002", receiverAccount);

        sender.addAccountNumber("1001");
        receiver.addAccountNumber("1002");

        zelleMenu = new ZelleMenu(new Scanner(""),accountManager, sender, bank);

        ZelleService.clearMoneyRequests();
    }

    @Test
    public void testRequestMoney() {
        zelleMenu.requestMoney(receiverAccount, senderAccount, 30.00);

        Assertions.assertEquals(1, new ZelleService().getRequestCount());
        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(0.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testRequestMoneyNegativeAmount() {
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> zelleMenu.requestMoney(receiverAccount, senderAccount, -30.00)
        );

        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
    }

    @Test
    public void testRequestMoneyZeroAmount() {
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> zelleMenu.requestMoney(receiverAccount, senderAccount, 0.00)
        );
    }

    @Test
    public void testRequestMoneyNullAccount() {
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> zelleMenu.requestMoney(null, senderAccount, 30.00)
        );
    }

    @Test
    public void testRequestMoneySameAccount() {
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> zelleMenu.requestMoney(senderAccount, senderAccount, 30.00)
        );
    }

    @Test
    public void testAcceptRequest() {
        zelleMenu.requestMoney(receiverAccount, senderAccount, 30.00);
        zelleMenu.acceptRequest(0);

        Assertions.assertEquals(70.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(30.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testDeclineRequest() {
        zelleMenu.requestMoney(receiverAccount, senderAccount, 30.00);
        zelleMenu.declineRequest(0);

        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(0.00, receiverAccount.getBalance(), 0.001);

        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> zelleMenu.acceptRequest(0)
        );
    }

    @Test
    public void testAcceptRequestInsufficientFunds() {
        zelleMenu.requestMoney(receiverAccount, senderAccount, 150.00);

        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> zelleMenu.acceptRequest(0)
        );

        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(0.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testCannotAcceptRequestTwice() {
        zelleMenu.requestMoney(receiverAccount, senderAccount, 30.00);
        zelleMenu.acceptRequest(0);

        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> zelleMenu.acceptRequest(0)
        );

        Assertions.assertEquals(70.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(30.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testCannotDeclineRequestTwice() {
        zelleMenu.requestMoney(receiverAccount, senderAccount, 30.00);
        zelleMenu.declineRequest(0);

        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> zelleMenu.declineRequest(0)
        );

        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(0.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testCancelRequest() {
        zelleMenu.requestMoney(receiverAccount, senderAccount, 30.00);
        zelleMenu.cancelRequest(0);

        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(0.00, receiverAccount.getBalance(), 0.001);

        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> zelleMenu.acceptRequest(0)
        );
    }

    @Test
    public void testAcceptRequestWithInvalidID() {
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> zelleMenu.acceptRequest(999)
        );

        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
    }

    @Test
    public void testDeclineRequestWithInvalidID() {
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> zelleMenu.declineRequest(999)
        );
    }

    @Test
    public void testAcceptRequestFrozenAccount() {
        zelleMenu.requestMoney(receiverAccount, senderAccount, 30.00);
        senderAccount.setFrozen(true);

        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> zelleMenu.acceptRequest(0)
        );

        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(0.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testSplitBill() {
        BankAccount thirdAccount = new BankAccount();
        thirdAccount.setCurrency("USD");

        Customer thirdPerson = new Customer("Alex Smith", "alex", "password");

        bank.registerExistingCustomer(thirdPerson);
        accountManager.registerExistingAccount("1003", thirdAccount);
        thirdPerson.addAccountNumber("1003");

        Scanner scanner = new Scanner(
            "2\njanedoe\n1002\nalex\n1003\n90\n"
        );

        ZelleMenu menu = new ZelleMenu(
            scanner, accountManager, sender, bank
        );

        menu.splitBill(senderAccount);

        Assertions.assertEquals(40.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(30.00, receiverAccount.getBalance(), 0.001);
        Assertions.assertEquals(30.00, thirdAccount.getBalance(), 0.001);
    }

    @Test
    public void testSplitBillInsufficientFunds() {
        BankAccount thirdAccount = new BankAccount();
        thirdAccount.setCurrency("USD");

        java.util.ArrayList<BankAccount> receivers =
            new java.util.ArrayList<>();
        receivers.add(receiverAccount);

        ZelleService service = new ZelleService();

        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> service.splitBill(senderAccount, receivers, 150.00)
        );

        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(0.00, receiverAccount.getBalance(), 0.001);
    }
}