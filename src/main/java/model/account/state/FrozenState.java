package model.account.state;

import model.account.Account;

public class FrozenState implements AccountState {

    @Override
    public void deposit(Account account, double amount) {
        throw new IllegalStateException(" Operation Failed: Account is FROZEN.");
    }
    @Override
    public void withdraw(Account account, double amount) {
        throw new IllegalStateException(" Operation Failed: Account is FROZEN.");
    }
    @Override
    public void activate(Account account) {
        account.setAccountState(new ActiveState());
        System.out.println("Account reactivated.");
    }
    @Override
    public void freeze(Account account) {
        System.out.println("Account is already frozen.");
    }

    @Override
    public void close(Account account) {
        account.setAccountState(new ClosedState());
    }

    @Override
    public String toString() { return "FROZEN"; }
}