package di;

import accounts.serialization.BankAccountJsonSerializer;
import accounts.serialization.BankAccountSerializer;
import accounts.serialization.BankAccountXmlSerializer;
import accounts.services.BankAccountService;
import accounts.services.IBankAccountService;
import accounts.services.decorators.BankAccountWithLoggerService;
import accounts.services.decorators.BankAccountWithLoggerWithTimeService;
import com.coreoz.wisp.Scheduler;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import currency.Currency;
import currency.ExchangeRateService;
import currency.FixedExchangeRateService;
import notifier.EmailNotifierService;
import notifier.NotifierService;

public class BankModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(NotifierService.class).to(EmailNotifierService.class);
        bind(IBankAccountService.class).to(BankAccountService.class);
        bind(BankAccountSerializer.class).to(BankAccountJsonSerializer.class);
        bind(BankAccountSerializer.class).annotatedWith(Names.named("xml")).to(BankAccountXmlSerializer.class);
        bind(ExchangeRateService.class).to(FixedExchangeRateService.class);
        bind(Currency.class).annotatedWith(Names.named("statementCurrency")).toInstance(Currency.EUR);
        bind(Scheduler.class).toInstance(new Scheduler());
    }

    @Provides
    @Singleton
    @Named("withLogger")
    IBankAccountService bankAccountWithLoggerService(BankAccountService bankAccountService) {
        return new BankAccountWithLoggerService(bankAccountService);
    }

    @Provides
    @Singleton
    @Named("withTimeLogger")
    IBankAccountService bankAccountWithTimeLoggerService(BankAccountService bankAccountService) {
        return new BankAccountWithLoggerWithTimeService(bankAccountService);
    }

    @Provides
    @Singleton
    @Named("withLoggerAndTimeLogger")
    IBankAccountService bankAccountWithLoggerAndTimeLoggerService(
            @Named("withTimeLogger") IBankAccountService bankAccountWithTimeLoggerService) {
        return new BankAccountWithLoggerService(bankAccountWithTimeLoggerService);
    }
}
