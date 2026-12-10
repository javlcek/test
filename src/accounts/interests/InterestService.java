package accounts.interests;

import accounts.BankAccount;
import accounts.SavingAccount;
import accounts.services.IBankAccountService;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import currency.Currency;
import transfer.DepositTransferService;

@Singleton
public class InterestService implements Runnable {

    @Inject
    IBankAccountService bankAccountService;

    @Inject
    InterestCalculationService interestCalculationService;

    @Inject
    DepositTransferService depositTransferService;

    @Override
    public void run() {
        for (BankAccount bankAccount : bankAccountService.getBankAccounts()) {
            if (bankAccount instanceof SavingAccount) {
                SavingAccount savingAccount = (SavingAccount) bankAccount;

                InterestResult interestResult = interestCalculationService.calculate(savingAccount);

                if (interestResult.amountToCredit <= 0) {
                    continue;
                }

                depositTransferService.deposit(savingAccount, interestResult.amountToCredit);

                Currency currency = savingAccount.getCurrency();

                System.out.println("Úročení účtu " + savingAccount.getAccountNumber()
                        + ": úrok " + currency.format(interestResult.interest)
                        + ", daň " + currency.format(interestResult.tax)
                        + ", připsáno " + currency.format(interestResult.amountToCredit)
                        + ", nový zůstatek " + currency.format(savingAccount.getBalance()));
            }
        }
    }
}
