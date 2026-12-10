
package test;

import main.BankAccount;
import main.ZelleService;

import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

public class ZelleServiceTest {

    private ZelleService zelleService;
    private BankAccount senderAccount;
    private BankAccount receiverAccount;

    @BeforeEach
    public void setUp() {
        zelleService = new ZelleService();
        ZelleService.clearMoneyRequests();

        senderAccount = new BankAccount();
        receiverAccount = new BankAccount();

        senderAccount.setCurrency("USD");
        receiverAccount.setCurrency("USD");

        senderAccount.deposit(100.00);
        receiverAccount.deposit(20.00);
    }

    @Test
    public void testSendMoney() {
        zelleService.sendMoney(senderAccount, receiverAccount, 30.00);

        Assertions.assertEquals(70.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(50.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testSendMoneyWithCurrencyConversion() {
        receiverAccount.setCurrency("EUR");

        zelleService.sendMoney(senderAccount, receiverAccount, 10.00);

        Assertions.assertEquals(90.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(29.20, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testSendMoneyUsingSpecifiedCurrency() {
        receiverAccount.setCurrency("EUR");

        zelleService.sendMoneyWithCurrencyChange(senderAccount, receiverAccount, 10.00, "EUR");

        Assertions.assertEquals(100.00 - (10.00 / 0.92), senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(30.00, receiverAccount.getBalance(), 0.001);
}

    @Test
    public void testSendMoneyInsufficientFunds() {
        Assertions.assertThrows(IllegalArgumentException.class,
            () -> zelleService.sendMoney(senderAccount, receiverAccount, 150.00));

        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(20.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testRequestMoney() {
        zelleService.requestMoney(receiverAccount, senderAccount, 30.00);

        Assertions.assertEquals(1, zelleService.getRequestCount());
        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(20.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testAcceptRequest() {
        zelleService.requestMoney(receiverAccount, senderAccount, 30.00);
        zelleService.acceptRequest(0);

        Assertions.assertEquals(70.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(50.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testAcceptRequestWithCurrencyConversion() {
        receiverAccount.setCurrency("EUR");

        zelleService.requestMoney(receiverAccount, senderAccount, 30.00);
        zelleService.acceptRequest(0);

        Assertions.assertEquals(100 - (30/0.92), senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(50.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testAcceptRequestInsufficientFunds() {
        zelleService.requestMoney(receiverAccount, senderAccount, 150.00);

        Assertions.assertThrows(IllegalArgumentException.class,
            () -> zelleService.acceptRequest(0));

        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(20.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testDeclineRequest() {
        zelleService.requestMoney(receiverAccount, senderAccount, 30.00);
        zelleService.declineRequest(0);

        Assertions.assertThrows(IllegalArgumentException.class,
            () -> zelleService.acceptRequest(0));

        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(20.00, receiverAccount.getBalance(), 0.001);
    }

    @Test
    public void testCancelRequest() {
        zelleService.requestMoney(receiverAccount, senderAccount, 30.00);
        zelleService.cancelRequest(0);

        Assertions.assertThrows(IllegalArgumentException.class,
            () -> zelleService.acceptRequest(0));
    }

    @Test
    public void testSplitBill() {
        BankAccount thirdAccount = new BankAccount();
        thirdAccount.setCurrency("USD");

        ArrayList<BankAccount> receivers = new ArrayList<>();
        receivers.add(receiverAccount);
        receivers.add(thirdAccount);

        zelleService.splitBill(senderAccount, receivers, 90.00);

        Assertions.assertEquals(40.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(50.00, receiverAccount.getBalance(), 0.001);
        Assertions.assertEquals(30.00, thirdAccount.getBalance(), 0.001);
    }

    @Test
    public void testSplitBillInsufficientFunds() {
        ArrayList<BankAccount> receivers = new ArrayList<>();
        receivers.add(receiverAccount);

        Assertions.assertThrows(IllegalArgumentException.class,
            () -> zelleService.splitBill(senderAccount, receivers, 300.00));

        Assertions.assertEquals(100.00, senderAccount.getBalance(), 0.001);
        Assertions.assertEquals(20.00, receiverAccount.getBalance(), 0.001);
    }
}