package currency;

public interface ExchangeRateService {

    double getRate(Currency from, Currency to);

    double convert(double amount, Currency from, Currency to);
}
