package service;

import model.account.Account;
import service.ExternalPaymentSystem;
import service.PaymentGateway;

public class PaymentAdapter implements PaymentGateway {
    private ExternalPaymentSystem externalSystem;

    public PaymentAdapter(ExternalPaymentSystem externalSystem) {
        this.externalSystem = externalSystem;
    }



    @Override
    public void processPayment(Account account, double amount) {
        String userId = account.getAccountNumber();
        externalSystem.makePayment(userId, amount);
    }
}