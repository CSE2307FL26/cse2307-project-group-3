package main;

import java.util.Scanner;
import java.util.List;

public class AdminMenu {

    private static final int LOGOUT_SELECTION = 7;

    private final Bank bank;
    private final Scanner keyboardInput;

    public AdminMenu(Bank bank, Scanner keyboardInput) {
        this.bank = bank;
        this.keyboardInput = keyboardInput;
    }

    public void run() {
        System.out.println("Admin login successful.");
        int selection;

        do {
            displayOptions();
            selection = MainMenu.getUserSelection(keyboardInput, LOGOUT_SELECTION);
            processInput(selection);
        } while (selection != LOGOUT_SELECTION);

        bank.logoutAdmin();
        System.out.println("Returning to welcome menu...");
    }

    private void displayOptions() {
        System.out.println("\n1. Deposit interest to an account");
        System.out.println("2. Collect fees from an account");
        System.out.println("3. Add new customer");
        System.out.println("4. View all customers and accounts");
        System.out.println("5. Freeze customer account");
        System.out.println("6. Unfreeze customer account");
        System.out.println("7. Return to welcome menu");
    }

    private void processInput(int selection) {
        switch (selection) {
            case 1 -> adminInterestDeposit();
            case 2 -> adminFeeCollection();
            case 3 -> adminAddCustomer();
            case 4 -> adminViewCustomers();
            case 5 -> adminFreezeAccount();
            case 6 -> adminUnfreezeAccount();
        }
    }

    private void adminInterestDeposit() {
        String number = MainMenu.getInput(keyboardInput, "Enter account number: ");
        double amount = MainMenu.getAmount(keyboardInput, "Enter interest amount: ");

        if (bank.depositInterest(number, amount)) {
            System.out.println("Interest deposited successfully.");
        } else {
            System.out.println("Failed to deposit interest.");
        }
    }

    private void adminFeeCollection() {
        String number = MainMenu.getInput(keyboardInput, "Enter account number: ");
        double amount = MainMenu.getAmount(keyboardInput, "Enter fee amount: ");

        if (bank.collectFees(number, amount)) {
            System.out.println("Fees collected successfully.");
        } else {
            System.out.println("Failed to collect fees.");
        }
    }

    private void adminAddCustomer() {
        String name = MainMenu.getInput(keyboardInput, "Enter customer's name: ");
        String username = MainMenu.getInput(keyboardInput, "Enter username: ");
        String password = MainMenu.getInput(keyboardInput, "Enter password: ");

        Customer customer = bank.addCustomer(name, username, password);

        if (customer != null) {
            System.out.println("Customer added successfully.");
            System.out.println("Account number: " + customer.getAccountNumbers().iterator().next());
        } else {
            System.out.println("Failed to add customer.");
        }
    }

    private void adminViewCustomers() {
        List<Customer> customers = bank.getCustomers();

        if (customers == null || customers.isEmpty()) {
            System.out.println("No customers available.");
            return;
        }
        System.out.println("Registered Customers:");

        for (Customer customer : customers) {
            System.out.println("Customer: " + customer.getCustomerName());
            MainMenu.displayAccounts(bank, customer, null);
        }
    }

    private void adminFreezeAccount() {
        String number = MainMenu.getInput(keyboardInput, "Enter account number to freeze: ");

        if (bank.freezeAccount(number)) {
            System.out.println("Account frozen successfully.");
        } else {
            System.out.println("Failed to freeze account.");
        }
    }

    private void adminUnfreezeAccount() {
        String number = MainMenu.getInput(keyboardInput, "Enter account number to unfreeze: ");

        if (bank.unfreezeAccount(number)) {
            System.out.println("Account unfrozen successfully.");
        } else {
            System.out.println("Failed to unfreeze account.");
        }
    }
}