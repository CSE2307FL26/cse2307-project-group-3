package main;

import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class MainMenu {

    private static final int CUSTOMER_LOGIN_SELECTION = 1;
    private static final int ADMIN_LOGIN_SELECTION = 2;
    private static final int EXIT_SELECTION = 3;

    private static final int DEPOSIT_SELECTION = 1;
    private static final int WITHDRAWAL_SELECTION = 2;
    private static final int CLOSE_ACCOUNT_SELECTION = 3;
    private static final int CHECK_BALANCE_SELECTION = 4;
    private static final int TRANSACTION_HISTORY_SELECTION = 5;
    private static final int TRANSFER_SELECTION = 6;
    private static final int CREATE_ACCOUNT_SELECTION = 7;
    private static final int SET_LOW_BALANCE = 8;
    private static final int SWITCH_ACCOUNT_SELECTION = 9;
    private static final int CREATE_JOINT_ACCOUNT_SELECTION = 10;
    private static final int LINK_ACCOUNT_SELECTION = 11;
    private static final int CUSTOMER_LOGOUT_SELECTION = 12;
    private static final int MAX_CUSTOMER_SELECTION = 12;

    private Customer customer;
    private Bank bank;
    private Scanner keyboardInput;
    private String activeAccountNumber;

    public MainMenu() {
        this.customer = null;
        this.bank = new Bank();
        this.keyboardInput = new Scanner(System.in);
        this.activeAccountNumber = null;

        Customer john = new Customer("John Doe", "jdoe1001", "password123");

        BankAccount demoAccount = new BankAccount();
        bank.registerExistingAccount("1001", demoAccount);
        john.addAccountNumber("1001");

        bank.registerExistingCustomer(john);
    }

    private void displayWelcomeMenu() {
        System.out.println("1. Customer login");
        System.out.println("2. Admin login");
        System.out.println("3. Exit");
    }

    private void loginAsCustomer() {
        System.out.print("Enter username: ");
        String username = keyboardInput.next();

        System.out.print("Enter password: ");
        String password = keyboardInput.next();

        Customer loggedInCustomer = bank.authenticateCustomer(username, password);

        if (loggedInCustomer == null) {
            System.out.println("Invalid username or password.");
            return;
        }
        customer = loggedInCustomer;
        activeAccountNumber = null;

        System.out.println("Login successful.");
        System.out.println("Welcome, " + customer.getCustomerName() + "!");

        selectAccount();
        customerOptions();
    }

    public void displayOptions() {
        System.out.println("Your Accounts:");

        Set<String> accountNumbers = customer.getAccountNumbers();

        if (accountNumbers.isEmpty()) {
            System.out.println("No accounts found.");
        } else {
            for (String accountNumber : accountNumbers) {
                BankAccount account = bank.getAccountForCustomer(customer, accountNumber);
                String accountStatus = "";

                if (accountNumber.equals(activeAccountNumber)) {
                    accountStatus += " (Selected)";
                }
                if (account != null && account.isFrozen()) {
                    accountStatus += " (Frozen)";
                }
                System.out.println("\tAccount " + accountNumber + accountStatus);
            }
        }
        System.out.println("1. Make a deposit");
        System.out.println("2. Make a withdrawal");
        System.out.println("3. Close an account");
        System.out.println("4. Check balance");
        System.out.println("5. View transaction history");
        System.out.println("6. Transfer to another account");
        System.out.println("7. Create additional account");
        System.out.println("8. Set low balance alert");
        System.out.println("9. Switch account");
        System.out.println("10. Create joint account");
        System.out.println("11. Link account");
        System.out.println("12. Log out");
    }

    public int getUserSelection(int max) {
        int selection = -1;

        while (selection < 1 || selection > max) {
            System.out.print("Please make a selection: ");

            if (keyboardInput.hasNextInt()) {
                selection = keyboardInput.nextInt();
            } else {
                keyboardInput.next();
                selection = -1;
            }
            if (selection < 1 || selection > max) {
                System.out.println("Invalid selection, please try again.");
            }
        }
        return selection;
    }

    public void processInput(int selection) {
        switch (selection) {
            case DEPOSIT_SELECTION:
                performDeposit();
                break;
            case WITHDRAWAL_SELECTION:
                performWithdrawal();
                break;
            case CLOSE_ACCOUNT_SELECTION:
                closeAccount();
                break;
            case CHECK_BALANCE_SELECTION:
                checkBalance();
                break;
            case TRANSACTION_HISTORY_SELECTION:
                viewTransactionHistory();
                break;
            case TRANSFER_SELECTION:
                performTransfer();
                break;
            case CREATE_ACCOUNT_SELECTION:
                createAdditionalAccount();
                break;
            case SET_LOW_BALANCE:
                setLowBalanceAlert();
                break;
            case SWITCH_ACCOUNT_SELECTION:
                selectAccount();
                break;
            case CREATE_JOINT_ACCOUNT_SELECTION:
                createJointAccount();
                break;
            case LINK_ACCOUNT_SELECTION:
                linkAccount();
                break;
            case CUSTOMER_LOGOUT_SELECTION:
                System.out.println("Logging out...");
                break;
            default:
                System.out.println("Invalid selection, please try again.");
        }
    }

    private void customerOptions() {
        int selection = -1;

        while (selection != CUSTOMER_LOGOUT_SELECTION) {
            displayOptions();
            selection = getUserSelection(MAX_CUSTOMER_SELECTION);
            processInput(selection);
            System.out.println();
        }
        customer = null;
        activeAccountNumber = null;
    }

    private void selectAccount() {
        if (customer.getAccountNumbers().isEmpty()) {
            System.out.println("You have no accounts.");
            return;
        }
        while (true) {
            System.out.println("Your Accounts:");

            for (String accountNumber : customer.getAccountNumbers()) {
                String accountStatus = "";

                if (bank.isJointAccount(accountNumber)) {
                    accountStatus += " (Joint)";
                }
                System.out.println("Account " + accountNumber + accountStatus);
            }

            System.out.print("Enter the account number you want to use: ");
            String accountNumber = keyboardInput.next();

            if (bank.getAccountForCustomer(customer, accountNumber) != null) {
                activeAccountNumber = accountNumber;
                System.out.println("Now using account " + activeAccountNumber);
                return;
            } else {
                System.out.println("Invalid account number. Please try again.");
            }
        }
    }

    private BankAccount getActiveAccount() {
        if (activeAccountNumber == null) {
            System.out.println("Please select an account first.");
            return null;
        }
        BankAccount account = bank.getAccountForCustomer(customer, activeAccountNumber);

        if (account == null) {
            System.out.println("Active account could not be found.");
        }
        return account;
    }

    private void performDeposit() {
        BankAccount account = getActiveAccount();

        if (account == null) {
            return;
        }
        System.out.print("How much would you like to deposit: ");
        double depositAmount = keyboardInput.nextDouble();

        try {
            account.deposit(depositAmount);
            System.out.println("Deposit successful.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Deposit could not be completed.");
        }
    }

    private void performWithdrawal() {
        BankAccount account = getActiveAccount();

        if (account == null) {
            return;
        }
        if (account.isFrozen()) {
            System.out.println("Withdrawal unavailable. This account is frozen.");
            return;
        }
        System.out.print("How much would you like to withdraw: ");
        double withdrawalAmount = keyboardInput.nextDouble();

        if (!Double.isFinite(withdrawalAmount) || withdrawalAmount <= 0) {
            System.out.println("Invalid withdrawal amount.");
            return;
        }
        if (account.getThreshold() > 0 && account.getBalance() - withdrawalAmount < account.getThreshold()) {
            System.out.println("This withdrawal would bring your balance below "
                    + "the set threshold of $" + account.getThreshold()
                    + ". Would you like to proceed? (Y/N):");
            String response = keyboardInput.next();

            if (!response.equalsIgnoreCase("Y")) {
                System.out.println("Withdrawal cancelled.");
                return;
            }
        }
        double amountNeeded = withdrawalAmount - account.getBalance();
        boolean withdrawn = bank.withdrawWithBackup(customer, activeAccountNumber, withdrawalAmount);

        if (withdrawn) {
            if (amountNeeded > 0) {
                System.out.printf("$%.2f covered by your linked account.%n", amountNeeded);
            }
            System.out.println("Withdrawal successful.");
        } else {
            System.out.println("Withdrawal could not be completed.");
        }
    }

    private void closeAccount() {
        if (getActiveAccount() == null) {
            return;
        }
        boolean isClosed = bank.closeAccount(customer, activeAccountNumber);

        if (isClosed) {
            System.out.println("Account closed successfully.");
            activeAccountNumber = null;

            if (!customer.getAccountNumbers().isEmpty()) {
                selectAccount();
            }
        } else {
            System.out.println("Account could not be closed. The account may have money in it.");
        }
    }

    private void checkBalance() {
        BankAccount account = getActiveAccount();

        if (account == null) {
            return;
        }
        System.out.println("Your current balance is: $" + account.getBalance());

        if (account.checkIfBelowThreshold()) {
            double amountNeeded = account.getThreshold() - account.getBalance();

            System.out.println("Warning: Your balance is below your threshold of $" + account.getThreshold());
            System.out.println("Deposit $" + amountNeeded + " to reach your threshold.");
        }
    }

    private void viewTransactionHistory() {
        BankAccount account = getActiveAccount();

        if (account == null) {
            return;
        }
        System.out.println("Transaction History for Account " + activeAccountNumber + ":");
        if (account.getTransactionHistory().isEmpty()) {
            System.out.println("No transactions recorded.");
            return;
        }
        for (String transaction : account.getTransactionHistory()) {
            System.out.println(transaction);
        }
    }

    private void createAdditionalAccount() {
        String accountNumber = bank.createAdditionalAccount(customer);

        System.out.println("Account created successfully.");
        System.out.println("Your new account number is: " + accountNumber);

        if (activeAccountNumber == null) {
            activeAccountNumber = accountNumber;
            System.out.println("Now using account " + activeAccountNumber);
        }
    }

    private void performTransfer() {
        BankAccount senderAccount = getActiveAccount();

        if (senderAccount == null) {
            return;
        }
        if (senderAccount.isFrozen()) {
            System.out.println("Transfer unavailable. This account is frozen.");
            return;
        }
        System.out.print("Enter the recipient's account number: ");
        String receiverAccountNumber = keyboardInput.next();

        System.out.print("How much would you like to transfer: ");
        double transferAmount = keyboardInput.nextDouble();

        if (!Double.isFinite(transferAmount) || transferAmount <= 0 || receiverAccountNumber.equals(activeAccountNumber)) {
            System.out.println("Transfer could not be completed.");
            return;
        }
        if (senderAccount.getThreshold() > 0 && senderAccount.getBalance() - transferAmount
                        < senderAccount.getThreshold()) {

            System.out.print("This transfer would bring your balance below "
                    + "your threshold of $" + senderAccount.getThreshold()
                    + ". Proceed? (Y/N): ");

            if (!keyboardInput.next().equalsIgnoreCase("Y")) {
                System.out.println("Transfer cancelled.");
                return;
            }
        }
        double amountNeeded = transferAmount - senderAccount.getBalance();
        boolean transferred = bank.transferMoney(customer, activeAccountNumber, receiverAccountNumber, transferAmount);

        if (transferred) {
            if (amountNeeded > 0) {
                System.out.printf("$%.2f covered by your linked account.%n", amountNeeded);
            }
            System.out.println("Transfer successful.");
        } else {
            System.out.println("Transfer could not be completed.");
        }
    }

    private void createJointAccount() {
        System.out.print("Enter the username of the other account owner: ");
        String otherUsername = keyboardInput.next();

        if (customer.getUsername().equals(otherUsername)) {
            System.out.println("You cannot create a joint account with yourself.");
            return;
        }
        String accountNumber = bank.createJointAccount(customer, otherUsername);

        if (accountNumber == null) {
            System.out.println("Joint account could not be created. " + "Please enter a valid existing customer's username.");
            return;
        }
        System.out.println("Joint account created successfully.");
        System.out.println("Account number: " + accountNumber);
        System.out.println("Both customers now have access to this account.");

        if (activeAccountNumber == null) { activeAccountNumber = accountNumber;
        }
    }

    private void linkAccount() {
        if (getActiveAccount() == null) {
            return;
        }
        System.out.print("Enter the account number to link as a backup: ");
        String backupAccountNumber = keyboardInput.next();
        boolean linked = bank.linkAccounts(customer, activeAccountNumber, backupAccountNumber);

        if (linked) {
            System.out.println("Backup account linked successfully.");
        } else {
            System.out.println("Could not link account. " + "Please select another account that you own.");
        }
    }

    private void adminInterestDeposit() {
        System.out.print("Enter the account number to deposit interest: ");
        String accountNumber = keyboardInput.next();

        System.out.print("Enter the interest amount: ");
        double interestAmount = keyboardInput.nextDouble();

        boolean interestDeposited = bank.depositInterest(accountNumber, interestAmount);

        if (interestDeposited) {
            System.out.println("Interest deposited successfully.");
        } else {
            System.out.println("Failed to deposit interest.");
        }
    }

    private void adminFeeCollection() {
        System.out.print("Enter the account number to collect fees from: ");
        String accountNumber = keyboardInput.next();

        System.out.print("Enter the fee amount: ");
        double feeAmount = keyboardInput.nextDouble();

        boolean feesCollected = bank.collectFees(accountNumber, feeAmount);

        if (feesCollected) {
            System.out.println("Fees collected successfully.");
        } else {
            System.out.println("Failed to collect fees.");
        }
    }

    private void adminAddCustomer() {
        keyboardInput.nextLine();

        System.out.print("Enter the customer's name: ");
        String customerName = keyboardInput.nextLine();

        System.out.print("Enter a username: ");
        String username = keyboardInput.next();

        System.out.print("Enter a password: ");
        String password = keyboardInput.next();

        Customer newCustomer = bank.addCustomer(customerName, username, password);

        if (newCustomer != null) {
            System.out.println("Customer added successfully.");
            System.out.println("Account number: " + newCustomer.getAccountNumbers().iterator().next());
        } else {
            System.out.println("Failed to add customer. Check the details or username.");
        }
    }

    private void adminViewCustomers() {
        List<Customer> customers = bank.getCustomers();

        if (customers == null) {
            System.out.println("Administrator access required.");
            return;
        }
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        System.out.println("Registered Customers:");

        for (Customer registeredCustomer : customers) {
            System.out.println("Customer: " + registeredCustomer.getCustomerName());
            Set<String> accountNumbers = registeredCustomer.getAccountNumbers();

            if (accountNumbers.isEmpty()) {
                System.out.println("\tNo accounts found.");
            } else {
                for (String accountNumber : accountNumbers) {
                    BankAccount account = bank.getAccountForCustomer(registeredCustomer, accountNumber);
                    String accountStatus = "";

                    if (bank.isJointAccount(accountNumber)) {
                        accountStatus += " (Joint)";
                    }
                    if (account != null && account.isFrozen()) {
                        accountStatus += " (Frozen)";
                    }
                    String backupAccountNumber = registeredCustomer.getLinkedAccount(accountNumber);

                    if (backupAccountNumber != null) {
                        accountStatus += " (Linked to " + backupAccountNumber + ")";
                    }
                    System.out.println("\tAccount " + accountNumber + accountStatus);
                }
            }
        }
    }

    private void adminFreezeAccount() {
        System.out.print("Enter the account number to freeze: ");
        String accountNumber = keyboardInput.next();

        boolean isFrozen = bank.freezeAccount(accountNumber);

        if (isFrozen) {
            System.out.println("Account " + accountNumber + " has been frozen.");
        } else {
            System.out.println("Failed to freeze account. " + "The account may not exist or may already be frozen.");
        }
    }

    private void adminUnfreezeAccount() {
        System.out.print("Enter the account number to unfreeze: ");
        String accountNumber = keyboardInput.next();

        boolean isUnfrozen = bank.unfreezeAccount(accountNumber);

        if (isUnfrozen) {
            System.out.println("Account " + accountNumber + " has been unfrozen.");
        } else {
            System.out.println("Failed to unfreeze account. " + "The account may not exist or may not be frozen.");
        }
    }

    private void adminOptions() {
        System.out.println("Admin login successful.");
        String selection = "";

        while (!selection.equals("7")) {
            System.out.println("1. Deposit interest to an account");
            System.out.println("2. Collect fees from an account");
            System.out.println("3. Add new customer");
            System.out.println("4. View all customers and accounts");
            System.out.println("5. Freeze customer account");
            System.out.println("6. Unfreeze customer account");
            System.out.println("7. Return to welcome menu");
            System.out.print("Please make a selection: ");

            selection = keyboardInput.next();

            switch (selection) {
                case "1":
                    adminInterestDeposit();
                    break;
                case "2":
                    adminFeeCollection();
                    break;
                case "3":
                    adminAddCustomer();
                    break;
                case "4":
                    adminViewCustomers();
                    break;
                case "5":
                    adminFreezeAccount();
                    break;
                case "6":
                    adminUnfreezeAccount();
                    break;
                case "7":
                    bank.logoutAdmin();
                    System.out.println("Returning to welcome menu...");
                    break;
                default:
                    System.out.println("Invalid selection, please try again.");
            }
        }
    }

    private void loginAsAdmin() {
        System.out.print("Please enter the admin password: ");
        String password = keyboardInput.next();

        if (bank.authenticateAdminLogin(password)) {
            adminOptions();
        } else {
            System.out.println("Invalid admin password.");
        }
    }
    
    private void setLowBalanceAlert() {
        BankAccount account = getActiveAccount();
        if (account == null) {
            return;
        }
        System.out.print("Suggested low balance threshold: $" + account.getBalance() * 0.1);
        System.out.print("\nEnter your preferred low balance alert threshold: ");
        double threshold = keyboardInput.nextDouble();

        if (threshold < 0) {
            System.out.println("Threshold cannot be negative.");
            return;
        }
        System.out.println("Would you like to set the low balance alert to all your accounts? (Y/N): ");
        String response = keyboardInput.next();

        if (response.equalsIgnoreCase("Y")) {
            for (String accountNumber : customer.getAccountNumbers()) {
                BankAccount customerAccount = bank.getAccountForCustomer(customer, accountNumber);
                if (customerAccount != null) {
                    customerAccount.setThreshold(threshold);
                }
            }
            System.out.println("Low balance alert threshold set to $" + threshold + " for all accounts.");
        } else {
            account.setThreshold(threshold);
            System.out.println("Low balance alert threshold set to $" + threshold + " for account " + activeAccountNumber + ".");
        }
    }

    public void run() {
        System.out.println("---------- Welcome to the 2307 Bank App! ----------");

        int selection = -1;

        while (selection != EXIT_SELECTION) {
            displayWelcomeMenu();
            selection = getUserSelection(EXIT_SELECTION);

            switch (selection) {
                case CUSTOMER_LOGIN_SELECTION:
                    loginAsCustomer();
                    break;
                case ADMIN_LOGIN_SELECTION:
                    loginAsAdmin();
                    break;
                case EXIT_SELECTION:
                    System.out.println("Exiting the app...");
                    break;
            }

            System.out.println();
        }
        System.out.println("----- Thank you for using the 2307 Bank App! -----");
    }

    public static void main(String[] args) {
        MainMenu bankApp = new MainMenu();
        bankApp.run();
    }
}