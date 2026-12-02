package model.account.state;

import model.account.Account;

public class ClosedState implements AccountState {
    @Override
    public void deposit(Account account, double amount) {
        throw new IllegalStateException("⛔️ Failed: Account is CLOSED permanently.");
    }
    @Override
    public void withdraw(Account account, double amount) {
        throw new IllegalStateException("⛔️ Failed: Account is CLOSED permanently.");
    }
    @Override
    public void activate(Account account) {
        throw new IllegalStateException("Cannot re-activate a CLOSED account.");
    }
    @Override
    public void freeze(Account account) {
    }

    @Override
    public void close(Account account) {
    }

    @Override
    public String toString() { return "CLOSED"; }
}