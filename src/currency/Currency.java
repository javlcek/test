package currency;

import java.util.Locale;

public enum Currency {

    CZK("Kč"),
    EUR("€"),
    USD("$"),
    GBP("£"),
    PLN("zł");

    private final String symbol;

    Currency(String symbol) {
        this.symbol = symbol;
    }

    public String format(double amount) {
        return String.format(Locale.ROOT, "%.2f %s", amount, symbol);
    }
}
