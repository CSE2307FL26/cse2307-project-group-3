package main;

import java.util.ArrayList;
import java.util.Scanner;

public class AdminMenu {

    private static final int LOGOUT_SELECTION = 8;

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
        System.out.println("7. Reverse Transaction");
        System.out.println("8. Return to welcome menu");
    }

    private void processInput(int selection) {
        switch (selection) {
            case 1 -> adjustBalance(true);
            case 2 -> adjustBalance(false);
            case 3 -> adminAddCustomer();
            case 4 -> adminViewCustomers();
            case 5 -> changeFrozenStatus(true);
            case 6 -> changeFrozenStatus(false);
            case 7 -> reverseTransaction();
        }
    }

    private void adjustBalance(boolean interest) {
        String accountNumber = MainMenu.getInput(keyboardInput, "Enter account number: ");
        double amount = MainMenu.getAmount(keyboardInput, "Enter amount: ");
        boolean success;

        if (interest) {
            success = bank.depositInterest(accountNumber, amount);
        } else {
            success = bank.collectFees(accountNumber, amount);
        }
        if (success) {
            System.out.println("Transaction successful.");
        } else {
            System.out.println("Transaction could not be completed.");
        }
    }

    private void adminReferralBonus(String referralCodeStr) {
        boolean success = bank.depositReferralBonus(Integer.parseInt(referralCodeStr));

        if (success) {
            System.out.println("Referral bonus deposited successfully.");
        } else {
            System.out.println("Referral bonus could not be deposited.");
        }
    }

    private void adminAddCustomer() {
        String name = MainMenu.getInput(keyboardInput, "Enter customer's name: ");
        String username = MainMenu.getInput(keyboardInput, "Enter username: ");
        String password = MainMenu.getInput(keyboardInput, "Enter password: ");
        String referralCodeStr = MainMenu.getInput(keyboardInput, "Enter referral code: ");

        Customer customer = bank.addCustomer(name, username, password);

        if (customer != null) {
            System.out.println("Customer added successfully.");

            if (referralCodeStr != null && !referralCodeStr.isBlank()) {
                adminReferralBonus(referralCodeStr);
            }

            for (String accountNumber : customer.getAccountNumbers()) {
                System.out.println("Account number: " + accountNumber);
            }
        } else {
            System.out.println("Failed to add customer.");
        }

        
    }

    private void adminViewCustomers() {
        ArrayList<Customer> customers = bank.getCustomers();

        if (customers == null || customers.isEmpty()) {
            System.out.println("No customers available.");
            return;
        }
        AccountManager accountManager = bank.getAccountManager();
        System.out.println("Registered Customers:");

        for (Customer customer : customers) {
            System.out.println("Customer: " + customer.getCustomerName());
            MainMenu.displayAccounts(accountManager, customer, null);
        }
    }

    private void changeFrozenStatus(boolean frozen) {
        String accountNumber = MainMenu.getInput(keyboardInput, "Enter account number: ");

        if (!bank.setAccountFrozen(accountNumber, frozen)) {
            System.out.println("Account status could not be changed.");
            return;
        }
        if (frozen) {
            System.out.println("Account " + accountNumber + " has been frozen.");
        } else {
            System.out.println("Account " + accountNumber + " has been unfrozen.");
        }
    }


    /*private void displayCustomerAccounts(Customer customer) {
        if (customer.getAccountNumbers().isEmpty()) {
            System.out.println("You have no accounts.");
            return;
        }
        while (true) {
            MainMenu.displayAccounts(accountManager, customer, activeAccountNumber);
            String accountNumber = MainMenu.getInput(keyboardInput, "Select an account: ");

            if (accountManager.getAccountForCustomer(customer, accountNumber) != null) {
                activeAccountNumber = accountNumber;
                System.out.println("Now using account " + accountNumber);
                return;
            }
            System.out.println("Invalid account number.");
        }
    }*/
   private void displayTransactionHistory(ArrayList<String> transactionHistory) {
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        System.out.println("Transaction History:");
        int i = 0;
        for (String transaction : transactionHistory) {
            System.out.println((i + 1) + ". " + transaction);
            i++;
        }
    }

    private void selectTransaction(BankAccount account, String accountNumber) {
        ArrayList<String> transactionHistory = account.getTransactionHistory();
        displayTransactionHistory(transactionHistory);

        if (transactionHistory.isEmpty()) {
            return;
        }

        System.out.println("Enter transaction ID: ");
        int transactionId = MainMenu.getUserSelection(keyboardInput, transactionHistory.size()) - 1;

        System.out.println("Reversing transaction: " + transactionHistory.get(transactionId));

        if (bank.reverseTransaction(accountNumber, transactionId)) {
            System.out.println("Transaction reversed successfully.");
        } else {
            System.out.println("Transaction could not be reversed.");
        }
    }

    private void reverseTransaction() {
        String customerUserName = MainMenu.getInput(keyboardInput, "Enter customer user name: ");
        Customer customer = bank.findCustomerByUsername(customerUserName);

        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }
        MainMenu.displayAccounts(bank.getAccountManager(), customer, null);
        String accountNumber = MainMenu.getInput(keyboardInput, "Enter account number: ");
        BankAccount account = bank.getAccountManager().getAccountForCustomer(customer, accountNumber);

        if (account == null) {
            System.out.println("Invalid account number.");
            return;
        }
        selectTransaction(account, accountNumber);
    }
}