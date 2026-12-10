package accounts.interests;

import accounts.SavingAccount;
import com.google.inject.Singleton;

@Singleton
public class InterestCalculationService {

    private static final double INTEREST_RATE = 0.05;

    private static final double TAX_RATE = 0.15;

    public InterestResult calculate(SavingAccount savingAccount) {
        double interest = this.calculateInterest(savingAccount);
        double tax = this.calculateTax(interest);

        InterestResult interestResult = new InterestResult();
        interestResult.interest = interest;
        interestResult.tax = tax;
        interestResult.amountToCredit = interest - tax;

        return interestResult;
    }

    private double calculateInterest(SavingAccount savingAccount) {
        return savingAccount.getBalance() * INTEREST_RATE;
    }

    private double calculateTax(double interest) {
        return interest * TAX_RATE;
    }
}
