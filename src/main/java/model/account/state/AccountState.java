package model.account.state;

import model.account.Account;

import java.io.Serializable;

public interface AccountState extends Serializable {
    void deposit(Account account, double amount);
    void withdraw(Account account, double amount);
    void activate(Account account);
    void freeze(Account account);
    void close(Account account);
}