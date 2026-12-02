package model.strategy;

public class CurrentInterestStrategy implements InterestStrategy {
    @Override
    public double calculateInterest(double balance) {
        return balance * 0.005;
    }
}