package model.account;

import model.strategy.InterestStrategy;

public class SavingsAccount extends Account {


    public SavingsAccount(String accountNumber, double balance, InterestStrategy strategy) {
        super(accountNumber, balance, strategy);
    }

    @Override
    public double getBalance() {
        return balance;
    }


}
