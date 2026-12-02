package model.account;

import model.strategy.InterestStrategy;

public class LoanAccount extends Account {
    public LoanAccount(String id, double loanAmount, InterestStrategy strategy) {
        super(id, loanAmount, strategy); // هنا الرصيد يمثل الدين
    }

@Override
public void deposit(double amount) {

    super.balance -= amount; // سداد الدين
    System.out.println("DEBUG: Loan Repayment...");
    notifyObservers("💰 Loan Repayment: " + amount);
}

    @Override
    public void withdraw(double amount) {
        super.balance += amount; // زيادة الدين
        System.out.println("DEBUG: Loan Increase...");
        notifyObservers("💸 Loan Increased: " + amount);
    }
}