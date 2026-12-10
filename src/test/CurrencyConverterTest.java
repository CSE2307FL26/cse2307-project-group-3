
package test;

import main.CurrencyConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

public class CurrencyConverterTest {

    private CurrencyConverter converter;

    @BeforeEach
    public void setUp() {
        converter = new CurrencyConverter();
    }

    @Test
    public void testUSDtoEUR() {
        double result = converter.convertCurrency(100.00, "USD", "EUR");

        Assertions.assertEquals(92, result, 0.001);
    }

    @Test
    public void testEURtoUSD() {
        double result = converter.convertCurrency(92.00, "EUR", "USD");

        Assertions.assertEquals(100, result, 0.001);
    }

    @Test
    public void testSameCurrency() {
        double result = converter.convertCurrency(100.00, "USD", "USD");

        Assertions.assertEquals(100.00, result, 0.001);
    }

    @Test
    public void testInvalidCurrency() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            converter.convertCurrency(100.00, "USD", "XYZ");
        });
    }

    @Test
    public void testNegativeAmount() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            converter.convertCurrency(-50.00, "USD", "EUR");
        });
    }

    @Test
    public void testZeroAmount() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            converter.convertCurrency(0.00, "USD", "EUR");
        });
    }

    @Test
    public void testInfiniteAmount() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            converter.convertCurrency(Double.POSITIVE_INFINITY, "USD", "EUR");
        });
    }
}
