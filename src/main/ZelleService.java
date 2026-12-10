
package main;

import java.util.ArrayList;

public class ZelleService {

    private final CurrencyConverter converter;
    private static final ArrayList<MoneyRequest> moneyRequests = new ArrayList<>();

    public ZelleService() {
        converter = new CurrencyConverter();
    }

    private static class MoneyRequest {
        private final BankAccount requester;
        private final BankAccount payer;
        private final double amount;
        private String status;

        public MoneyRequest(BankAccount requester, BankAccount payer, double amount) {
            this.requester = requester;
            this.payer = payer;
            this.amount = amount;
            this.status = "Pending";
        }
    }

    public void sendMoney(BankAccount sender, BankAccount receiver, double amount) {
        validateAccounts(sender, receiver, amount);

        double deposited = converter.convertCurrency(amount, sender.getCurrency(), receiver.getCurrency());

        if (amount > sender.getBalance()) {
            throw new IllegalArgumentException("Insufficient funds.");
    }

        sender.transferOut(amount);
        receiver.transferIn(deposited);

        printTransaction(amount, sender, deposited, receiver);
}

    public void sendMoneyWithCurrencyChange(BankAccount sender, BankAccount receiver, double amount, String currency) {
        validateAccounts(sender, receiver, amount);

        double withdrawn = converter.convertCurrency(amount, currency, sender.getCurrency());
        double deposited = converter.convertCurrency(amount, currency, receiver.getCurrency());

        if (withdrawn > sender.getBalance()) {
        throw new IllegalArgumentException("Insufficient funds.");
    }

        sender.transferOut(withdrawn);
        receiver.transferIn(deposited);

        printTransaction(withdrawn, sender, deposited, receiver);
}

    private void printTransaction(double withdrawn, BankAccount sender, double deposited, BankAccount receiver) {
        System.out.println("Money sent successfully!");
        System.out.printf("Amount withdrawn: %.2f %s%n",
            withdrawn, sender.getCurrency());
        System.out.printf("Amount received: %.2f %s%n",
            deposited, receiver.getCurrency());
    }


    public void requestMoney(BankAccount requester, BankAccount payer, double amount) {
        validateAccounts(requester, payer, amount);
        moneyRequests.add(new MoneyRequest(requester, payer, amount));

        int requestId = moneyRequests.size() - 1;
        System.out.println("Money request sent!");
        System.out.println("Requested: " + amount + " " + requester.getCurrency());
        System.out.println("Request ID: " + requestId);
        System.out.println("Status: Pending");
    }

    public void acceptRequest(int requestIndex) {
        MoneyRequest request = getRequest(requestIndex);
        validatePendingRequest(request);

        BankAccount payer = request.payer;
        BankAccount requester = request.requester;

        validateAccounts(payer, requester, request.amount);

        double withdrawn = converter.convertCurrency(
            request.amount, requester.getCurrency(), payer.getCurrency()
        );

        if (withdrawn > payer.getBalance()) {
            throw new IllegalArgumentException("Insufficient funds.");
        }

        payer.transferOut(withdrawn);
        requester.transferIn(request.amount);
        request.status = "Accepted";
        System.out.println("Money request accepted!");
    }

    public void declineRequest(int requestIndex) {
        MoneyRequest request = getRequest(requestIndex);
        validatePendingRequest(request);
        request.status = "Declined";
        System.out.println("Money request declined.");
    }

    public void cancelRequest(int requestIndex) {
        MoneyRequest request = getRequest(requestIndex);
        validatePendingRequest(request);
        request.status = "Cancelled";
        System.out.println("Money request cancelled.");
    }


    private MoneyRequest getRequest(int index) {
        if (index < 0 || index >= moneyRequests.size()) {
            throw new IllegalArgumentException("Invalid request.");
        }
        return moneyRequests.get(index);
    }

    private void validatePendingRequest(MoneyRequest request) {
        if (!request.status.equals("Pending")) {
            throw new IllegalArgumentException(
                "Request has already been processed."
            );
        }
    }

    public int getRequestCount() {
        return moneyRequests.size();
    }

    public String getRequestDetails(int index) {
        MoneyRequest request = getRequest(index);
        return "Request ID: " + index
            + "\nAmount: " + request.amount + " " + request.requester.getCurrency()
            + "\nStatus: " + request.status
            + "\n-------------------------";
    }

    public boolean isPendingForAccount(int index, BankAccount account) {
        if (index < 0 || index >= moneyRequests.size()) {
            return false;
        }

        MoneyRequest request = moneyRequests.get(index);
        return request.payer == account && request.status.equals("Pending");
    }

    public static void clearMoneyRequests() {
        moneyRequests.clear();
    }

    public void splitBill(BankAccount sender, ArrayList<BankAccount> receivers, double totalAmount) {
        validateSplitBill(sender, receivers, totalAmount);

        double share = totalAmount / (receivers.size() + 1);
        ArrayList<Double> convertedAmounts = convertShares(sender, receivers, share);

        sender.transferOut(share * receivers.size());
        depositShares(receivers, convertedAmounts);
        System.out.printf("Your share: %.2f %s%n", share, sender.getCurrency());
        System.out.println("Bill split successfully!");
    }

    private void validateSplitBill(BankAccount sender, ArrayList<BankAccount> receivers, double total) {
        if (sender == null || receivers == null || receivers.isEmpty()
                || !Double.isFinite(total) || total <= 0) {
            throw new IllegalArgumentException("Invalid bill split.");
        }

        if (sender.isFrozen() || total > sender.getBalance()) {
            throw new IllegalArgumentException("Invalid sender account or amount.");
        }

        validateReceivers(sender, receivers);
    }

    private void validateReceivers(BankAccount sender, ArrayList<BankAccount> receivers) {
        for (int i = 0; i < receivers.size(); i++) {
            BankAccount receiver = receivers.get(i);

            if (receiver == null || receiver == sender || receiver.isFrozen()
                    || receivers.indexOf(receiver) != i) {
                throw new IllegalArgumentException("Invalid recipient account.");
            }
        }
    }

    private ArrayList<Double> convertShares(BankAccount sender,ArrayList<BankAccount> receivers, double share) {
        ArrayList<Double> amounts = new ArrayList<>();

        for (BankAccount receiver : receivers) {
            double converted = converter.convertCurrency(
                share, sender.getCurrency(), receiver.getCurrency()
            );
            amounts.add(converted);
        }
        return amounts;
    }

    private void depositShares(ArrayList<BankAccount> receivers,ArrayList<Double> amounts) {
        for (int i = 0; i < receivers.size(); i++) {
            receivers.get(i).transferIn(amounts.get(i));
        }
    }

    private void validateAccounts(BankAccount sender, BankAccount receiver,double amount) {
        if (sender == null || receiver == null
                || !Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Invalid transaction.");
        }

        if (sender == receiver) {
            throw new IllegalArgumentException("Cannot send money to yourself.");
        }

        if (sender.isFrozen() || receiver.isFrozen()) {
            throw new IllegalArgumentException("One of the accounts is frozen.");
        }
    }
}
