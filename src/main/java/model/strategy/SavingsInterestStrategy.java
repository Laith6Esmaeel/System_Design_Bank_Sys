package model.strategy;

public class SavingsInterestStrategy implements InterestStrategy {
    @Override
    public double calculateInterest(double balance) {
        return balance * 0.025;
    }
}