package model.account;

import model.account.state.AccountState;
import model.account.state.ActiveState;
import model.strategy.InterestStrategy;
import model.observer.Subject; // سنعرفها لاحقاً

import java.io.Serializable;

public abstract class Account extends Subject implements Serializable {
    protected String accountNumber;
    protected double balance;
    public AccountState state; // State Pattern
    protected InterestStrategy interestStrategy; // Strategy Pattern

    public Account(String accountNumber, double balance, InterestStrategy strategy) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.interestStrategy = strategy;
        this.state = new ActiveState();
    }

    public void setAccountState(AccountState state) {
        this.state = state;
    }


public synchronized  void deposit(double amount) {
    System.out.println("DEBUG: Inside Account.deposit() -> Updating State...");

    state.deposit(this, amount);

    System.out.println("DEBUG: Sending NotifyObservers...");
    notifyObservers(" Deposit: " + amount);
}



public synchronized  void withdraw(double amount) {
    System.out.println("DEBUG: Inside Account.withdraw() -> Updating State...");

    state.withdraw(this, amount);

    System.out.println("DEBUG: Sending NotifyObservers...");
    notifyObservers(" Withdraw: " + amount);
}



    public String getStateName() {
        return state.toString();
    }
    public double calculateInterest() {
        return interestStrategy.calculateInterest(balance);
    }

    // Getters & Setters
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public String getAccountNumber() { return accountNumber; }
}