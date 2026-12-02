package model.account;

import model.strategy.InterestStrategy;

public class InvestmentAccount extends Account {
    public InvestmentAccount(String accountNumber, double balance, InterestStrategy strategy) {
        super(accountNumber, balance, strategy);
    }
}