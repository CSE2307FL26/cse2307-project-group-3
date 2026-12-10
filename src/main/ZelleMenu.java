
package main;

import java.util.ArrayList;
import java.util.Scanner;

public class ZelleMenu {

    private final Scanner keyboardInput;
    private final AccountManager accountManager;
    private final Customer customer;
    private final Bank bank;
    private final ZelleService zelleService;

    public ZelleMenu(Scanner keyboardInput, AccountManager accountManager, Customer customer, Bank bank) {
        this.keyboardInput = keyboardInput;
        this.accountManager = accountManager;
        this.customer = customer;
        this.bank = bank;
        this.zelleService = new ZelleService();
    }

    public void displayZelleMenu(BankAccount activeAccount) {
        System.out.println("\nWelcome to Zelle!");
        System.out.println("1. Request Money");
        System.out.println("2. Send Money");
        System.out.println("3. Split Bill");
        System.out.println("4. Manage Money Requests");
        System.out.println("5. Exit");

        int selection = MainMenu.getUserSelection(keyboardInput, 5);
        processInput(selection, activeAccount);
    }

    private void processInput(int selection, BankAccount activeAccount) {
        switch (selection) {
            case 1 -> requestMoneyHelper(activeAccount);
            case 2 -> sendMoneyHelper(activeAccount);
            case 3 -> splitBill(activeAccount);
            case 4 -> manageRequests(activeAccount);
            case 5 -> System.out.println("Exiting Zelle menu.");
            default -> System.out.println("Invalid selection.");
        }
    }

    public void sendMoneyHelper(BankAccount senderAccount) {
        BankAccount receiverAccount = selectRecipientAccount();
        if (receiverAccount == null) return;

        String currency = MainMenu.getInput(keyboardInput,
            "Enter currency to send (USD, EUR, GBP, etc.): ").toUpperCase();
        double amount = MainMenu.getAmount(keyboardInput, "Enter amount to send: ");

        try {
            zelleService.sendMoney(senderAccount, receiverAccount, amount, currency);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private BankAccount selectRecipientAccount() {
        String username = MainMenu.getInput(
            keyboardInput, "Enter recipient's username: "
        );
        Customer recipient = bank.findCustomerByUsername(username);

        if (recipient == null || recipient == customer) {
            System.out.println("Invalid recipient.");
            return null;
        }
        return selectCustomerAccount(recipient);
    }

    private BankAccount selectCustomerAccount(Customer recipient) {
        if (recipient.getAccountNumbers().isEmpty()) {
            System.out.println("This customer has no accounts.");
            return null;
        }

        System.out.println("Available accounts:");
        for (String number : recipient.getAccountNumbers()) {
            System.out.println(number);
        }

        String number = MainMenu.getInput(keyboardInput, "Enter account number: ");
        BankAccount account = accountManager.getAccountForCustomer(recipient, number);

        if (account == null) System.out.println("Invalid account.");
        return account;
    }

    public void requestMoney(BankAccount requester, BankAccount payer, double amount) {
        zelleService.requestMoney(requester, payer, amount);
    }

    public void requestMoneyHelper(BankAccount requesterAccount) {
        String username = MainMenu.getInput(keyboardInput, "Enter the username of the person you want to request money from: ");
        Customer payer = bank.findCustomerByUsername(username);

        if (payer == null || payer == customer) {
            System.out.println("Invalid recipient.");
            return;
        }

        BankAccount payerAccount = selectCustomerAccount(payer);
        if (payerAccount == null) return;

        double amount = MainMenu.getAmount(keyboardInput, "Enter the amount you want to request: ");
        
        try {
            requestMoney(requesterAccount, payerAccount, amount);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void acceptRequest(int requestIndex) {
        zelleService.acceptRequest(requestIndex);
    }

    public void cancelRequest(int requestIndex) {
        zelleService.cancelRequest(requestIndex);
    }

    public void declineRequest(int requestIndex) {
        zelleService.declineRequest(requestIndex);
    }

    public void displayRequests() {
        int count = zelleService.getRequestCount();
        if (count == 0) {
            System.out.println("No money requests.");
            return;
        }

        for (int i = 0; i < count; i++) {
            System.out.println(zelleService.getRequestDetails(i));
        }
    }

    public void splitBill(BankAccount senderAccount) {
        ArrayList<BankAccount> receivers = collectSplitRecipients();
        if (receivers == null) return;

        double totalAmount = MainMenu.getAmount(keyboardInput, "Enter total bill amount: ");
        
        try {
            zelleService.splitBill(senderAccount, receivers, totalAmount);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private ArrayList<BankAccount> collectSplitRecipients() {
        int numberOfPeople = (int) MainMenu.getAmount(keyboardInput, "How many people are splitting the bill? ");
        if (numberOfPeople <= 0) {
            System.out.println("Invalid number of people.");
            return null;
        }

        ArrayList<BankAccount> receivers = new ArrayList<>();
        for (int i = 0; i < numberOfPeople; i++) {
            BankAccount receiver = selectRecipientAccount();
            if (receiver == null) return null;
            receivers.add(receiver);
        }
        return receivers;
    }

    private void viewPendingRequests(BankAccount activeAccount) {
        boolean foundRequest = false;

        for (int i = 0; i < zelleService.getRequestCount(); i++) {
            if (zelleService.isPendingForAccount(i, activeAccount)) {
                System.out.println(zelleService.getRequestDetails(i));
                foundRequest = true;
            }
        }

        if (!foundRequest) {
            System.out.println("You have no pending money requests.");
        }
    }

    private void manageRequests(BankAccount activeAccount) {
        System.out.println("\n--- Money Requests ---");
        System.out.println("1. View Pending Requests");
        System.out.println("2. Accept a Request");
        System.out.println("3. Decline a Request");
        System.out.println("4. Cancel a Request");
        System.out.println("5. Return to Zelle Menu");

        int selection = MainMenu.getUserSelection(keyboardInput, 5);
        processRequestMenu(selection, activeAccount);
    }

    private void processRequestMenu(int selection, BankAccount activeAccount) {
        switch (selection) {
            case 1 -> viewPendingRequests(activeAccount);
            case 2 -> processRequest(activeAccount, true);
            case 3 -> processRequest(activeAccount, false);
            case 4 -> cancelRequestHelper(activeAccount);
            case 5 -> System.out.println("Returning to Zelle menu.");
            default -> System.out.println("Invalid selection.");
        }
    }

    private void cancelRequestHelper(BankAccount activeAccount) {
        int requestIndex = getRequestIndex();
        if (requestIndex < 0) return;

        if (!zelleService.isPendingForAccount(requestIndex, activeAccount)) {
            System.out.println("This request is unavailable.");
            return;
        }

        try {
            cancelRequest(requestIndex);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void processRequest(BankAccount activeAccount, boolean accept) {
        viewPendingRequests(activeAccount);
        int requestIndex = getRequestIndex();
        if (requestIndex < 0) return;

        if (!zelleService.isPendingForAccount(requestIndex, activeAccount)) {
            System.out.println("This request is unavailable.");
            return;
        }
        processRequestAction(requestIndex, accept);
    }

    private int getRequestIndex() {
        System.out.print("Enter the request ID: ");
        if (!keyboardInput.hasNextInt()) {
            System.out.println("Invalid request ID.");
            keyboardInput.nextLine();
            return -1;
        }
        int index = keyboardInput.nextInt();
        keyboardInput.nextLine();
        return index;
    }

    private void processRequestAction(int index, boolean accept) {
        try {
            if (accept) {
                acceptRequest(index);
            } else {
                declineRequest(index);
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void clearMoneyRequests() {
        ZelleService.clearMoneyRequests();
    }
}
