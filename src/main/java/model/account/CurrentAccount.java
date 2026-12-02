package model.account;

import model.strategy.InterestStrategy;

public class CurrentAccount extends Account {
    public CurrentAccount(String id, double balance, InterestStrategy strategy) {
        super(id, balance, strategy);
    }
}