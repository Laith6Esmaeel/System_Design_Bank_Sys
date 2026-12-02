package model.account.state;

import model.account.Account;
import model.account.state.AccountState;
import model.account.state.FrozenState;

public class ActiveState  implements AccountState  {
    @Override
    public void deposit(Account account, double amount) {
        account.setBalance(account.getBalance() + amount);
        System.out.println("Deposited: " + amount);
    }

    @Override
    public void withdraw(Account account, double amount) {
        if (account.getBalance() >= amount) {
            account.setBalance(account.getBalance() - amount);
            System.out.println("Withdrawn: " + amount);
        } else {
            System.out.println("Insufficient funds.");
        }
    }
    @Override
    public String toString() { return "ACTIVE"; }
    @Override
    public void activate(Account account) { System.out.println("Already active"); }

    @Override
    public void freeze(Account account) {
        account.setAccountState(new FrozenState());
        System.out.println("Account is now frozen.");
    }

    @Override
    public void close(Account account) { System.out.println("Account closed."); }
}