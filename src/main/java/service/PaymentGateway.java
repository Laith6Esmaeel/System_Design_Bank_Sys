package service;

import model.account.Account;

public interface PaymentGateway {
    void processPayment(Account account, double amount);
}