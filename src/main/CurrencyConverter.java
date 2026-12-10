package main;

import java.util.HashMap;
import java.util.Map;

public class CurrencyConverter {


    private final Map<String, Double> exchangeRates;

    public CurrencyConverter() {
        exchangeRates = new HashMap<>();

        // Example rates relative to USD
        exchangeRates.put("USD", 1.0);
        exchangeRates.put("EUR", 0.92);
        exchangeRates.put("GBP", 0.79);
        exchangeRates.put("CAD", 1.36);
        exchangeRates.put("AUD", 1.52);
        exchangeRates.put("JPY", 150.00);
        exchangeRates.put("CHF", 0.88);
        exchangeRates.put("RMB", 7.24);
        exchangeRates.put("MXN", 17.10);
        exchangeRates.put("INR", 83.00);
    }

    
    public double convertCurrency(double amount, String senderCurrency, String receiverCurrency) {

        if (amount <= 0 || !Double.isFinite(amount)) {
        throw new IllegalArgumentException("Invalid amount.");
        }

        if (!exchangeRates.containsKey(senderCurrency) || !exchangeRates.containsKey(receiverCurrency)) {
        throw new IllegalArgumentException("Unsupported currency.");
        }

        double amountInUSD = amount / exchangeRates.get(senderCurrency);
        return amountInUSD * exchangeRates.get(receiverCurrency);
}

    public double convertBalanceCurrency(double amount, String accountCurrency, String selectedCurrency) {

        if (amount < 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException("Invalid balance.");
    }

        if (!exchangeRates.containsKey(accountCurrency) || !exchangeRates.containsKey(selectedCurrency)) {
        throw new IllegalArgumentException("Unsupported currency.");
    }

    double amountInUSD = amount / exchangeRates.get(accountCurrency);

    double convertedAmount = amountInUSD * exchangeRates.get(selectedCurrency);

    return convertedAmount;
}

}
