package accounts.statements;

import accounts.BankAccount;
import currency.Currency;
import currency.ExchangeRateService;
import person.AccountOwner;

import java.util.List;
import java.util.Locale;

public class AccountStatementService {

    private static final String SEPARATOR = "-".repeat(52);

    private static final String LABEL_FORMAT = "%-18s%s";

    ExchangeRateService exchangeRateService;

    public AccountStatementService(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    public void printStatement(BankAccount bankAccount, Currency targetCurrency) {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println("VÝPIS ÚČTU " + bankAccount.getAccountNumber());
        this.printLine("Typ účtu", bankAccount.getClass().getSimpleName());
        this.printLine("Vlastník", this.describeOwner(bankAccount.getAccountOwner()));
        this.printLine("Měna účtu", bankAccount.getCurrency().name());
        this.printLine("Zůstatek", bankAccount.getCurrency().format(bankAccount.getBalance()));
        this.printLine("Přepočet na " + targetCurrency, this.convertBalance(bankAccount, targetCurrency));
        System.out.println(SEPARATOR);
    }

    public void printStatements(List<BankAccount> bankAccounts, Currency targetCurrency) {
        for (BankAccount bankAccount : bankAccounts) {
            this.printStatement(bankAccount, targetCurrency);
        }
    }

    private String convertBalance(BankAccount bankAccount, Currency targetCurrency) {
        Currency accountCurrency = bankAccount.getCurrency();
        double converted = exchangeRateService.convert(bankAccount.getBalance(), accountCurrency, targetCurrency);
        String amount = targetCurrency.format(converted);

        if (accountCurrency == targetCurrency) {
            return amount + " (účet je v této měně)";
        }

        double rate = exchangeRateService.getRate(accountCurrency, targetCurrency);

        return String.format(Locale.ROOT, "%s (kurz 1 %s = %.4f %s)",
                amount, accountCurrency, rate, targetCurrency);
    }

    private String describeOwner(AccountOwner accountOwner) {
        return accountOwner.getName() + " " + accountOwner.getLastName();
    }

    private void printLine(String label, String value) {
        System.out.println(LABEL_FORMAT.formatted(label + ":", value));
    }
}
