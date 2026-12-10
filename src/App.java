import accounts.BankAccount;
import accounts.InterestPoint;
import accounts.StudentAccount;
import accounts.interests.InterestService;
import accounts.serialization.BankAccountSerializer;
import accounts.services.IBankAccountService;
import accounts.statements.AccountStatementService;
import com.coreoz.wisp.Scheduler;
import com.coreoz.wisp.schedule.Schedules;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import currency.Currency;
import notifier.NotifierService;
import person.AccountOwner;
import person.services.AccountOwnerService;
import transfer.DepositTransferService;
import transfer.WithdrawTransferService;

import java.time.Duration;


public class App {

    @Inject
    private AccountOwnerService accountOwnerService;

    @Inject
    private NotifierService notifierService;

    @Inject
    private IBankAccountService bankAccountService;

    @Inject
    @Named("withLogger")
    private IBankAccountService bankAccountWithLoggerService;

    @Inject
    @Named("withTimeLogger")
    private IBankAccountService bankAccountWithTimeLoggerService;

    @Inject
    @Named("withLoggerAndTimeLogger")
    private IBankAccountService bankAccountWithLoggerAndTimeLoggerService;

    @Inject
    @Named("xml")
    private BankAccountSerializer bankAccountXmlSerializer;

    @Inject
    private BankAccountSerializer bankAccountJsonSerializer;

    @Inject
    private AccountStatementService accountStatementService;

    @Inject
    private DepositTransferService depositTransferService;

    @Inject
    private WithdrawTransferService withdrawTransferService;

    @Inject
    @Named("statementCurrency")
    private Currency statementCurrency;

    @Inject
    private InterestService interestService;

    @Inject
    private Scheduler scheduler;

    public void run() {

        AccountOwner accountOwner = this.accountOwnerService.createAccountOwner("Tomas", "Pesek");

        System.out.println("ORIGINAL");
        BankAccount bankAccount = bankAccountService.createCurrentBankAccount(accountOwner, 500, Currency.CZK);
        System.out.println("========");

        System.out.println("WITH LOGGER");
        BankAccount studentAccount = bankAccountWithLoggerService.createStudentBankAccount(accountOwner, 500, "Delta", Currency.EUR);
        System.out.println("========");

        System.out.println("WITH TIME LOGGER");
        BankAccount savingAccount = bankAccountWithTimeLoggerService.createSavingBankAccount(accountOwner, 500, Currency.USD);
        System.out.println("========");

        System.out.println("WITH LOGGER AND TIME LOGGER");
        BankAccount businessAccount = bankAccountWithLoggerAndTimeLoggerService.createBusinessBankAccount(accountOwner, 500, Currency.CZK);
        System.out.println("========");

        String bankAccountXml = this.bankAccountXmlSerializer.serialize(bankAccount);
        String bankAccountXmlAll = this.bankAccountXmlSerializer.serializeAll(bankAccountService.getBankAccounts());

        String bankAccountJson = this.bankAccountJsonSerializer.serialize(bankAccount);
        String bankAccountJsonAll = this.bankAccountJsonSerializer.serializeAll(bankAccountService.getBankAccounts());

        System.out.println(bankAccountXml);
        System.out.println(bankAccountXmlAll);

        System.out.println(bankAccountJson);
        System.out.println(bankAccountJsonAll);


        for (BankAccount account: bankAccountService.getBankAccounts()){
            if (account instanceof InterestPoint) {
                ((InterestPoint)account).calculateInterest();
            }
        }

        for (BankAccount account: bankAccountService.getBankAccounts()){

            if (account instanceof StudentAccount) {
                StudentAccount stdAccount = (StudentAccount) account;
                System.out.println("school: " + stdAccount.getSchoolName());
            }

            System.out.println("balance: " + account.getBalance());

        }

        printBalance(bankAccount);

        this.depositTransferService.deposit(bankAccount, 400);
        this.depositTransferService.deposit(bankAccount, 100);
        this.depositTransferService.deposit(bankAccount, 200);
        this.depositTransferService.deposit(bankAccount, 600);

        printBalance(bankAccount);

        this.withdrawTransferService.withdraw(bankAccount, 300);
        this.withdrawTransferService.withdraw(bankAccount, 300);

        this.withdrawTransferService.withdraw(bankAccount, 100);
        this.withdrawTransferService.withdraw(bankAccount, 50);
        this.withdrawTransferService.withdraw(bankAccount, 400);

        printBalance(bankAccount);

        this.accountStatementService.printStatements(bankAccountService.getBankAccounts(), this.statementCurrency);

        this.scheduler.schedule("Úročení spořících účtů", this.interestService,
                Schedules.afterInitialDelay(Schedules.fixedDelaySchedule(Duration.ofMinutes(1)), Duration.ZERO));

        while (true) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private static void printBalance(BankAccount bankAccount) {
        System.out.println("balance: " + bankAccount.getBalance());
    }

}
