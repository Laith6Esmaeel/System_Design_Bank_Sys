package model.strategy;

public class InvestmentInterestStrategy implements InterestStrategy {
    @Override
    public double calculateInterest(double balance) {
        return balance * 0.5;
    }
}