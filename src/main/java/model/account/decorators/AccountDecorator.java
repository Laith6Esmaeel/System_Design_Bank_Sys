package model.account.decorators;

import model.account.Account;

public abstract class AccountDecorator extends Account {
    protected Account decoratedAccount;

    public AccountDecorator(Account account) {
        super(account.getAccountNumber(), account.getBalance(), null);
        this.decoratedAccount = account;
    }

    @Override
    public double getBalance() {
        return decoratedAccount.getBalance();
    }

    @Override
    public String getStateName() {
        return decoratedAccount.getStateName() + " (Decorated)";
    }

    @Override
    public void deposit(double amount) {
        decoratedAccount.deposit(amount);
    }

    @Override
    public void withdraw(double amount) {
        decoratedAccount.withdraw(amount);
    }

    @Override
    public double calculateInterest() {
        return decoratedAccount.calculateInterest();
    }
}