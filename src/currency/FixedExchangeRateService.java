package currency;

import java.util.Map;

public class FixedExchangeRateService implements ExchangeRateService {

    private static final Map<Currency, Double> RATES_TO_BASE = Map.of(
            Currency.CZK, 1.0,
            Currency.EUR, 25.0,
            Currency.USD, 23.0,
            Currency.GBP, 29.0,
            Currency.PLN, 5.8);

    public double getRate(Currency from, Currency to) {
        return rateToBase(from) / rateToBase(to);
    }

    public double convert(double amount, Currency from, Currency to) {
        return amount * getRate(from, to);
    }

    private double rateToBase(Currency currency) {
        Double rate = RATES_TO_BASE.get(currency);

        if (rate == null) {
            throw new IllegalArgumentException("Chybí kurz pro měnu " + currency);
        }

        return rate;
    }
}
