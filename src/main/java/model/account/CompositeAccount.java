package model.account;

import java.util.ArrayList;
import java.util.List;

//  Composite Pattern
public class CompositeAccount extends Account {
    private List<Account> childAccounts = new ArrayList<>();

    public CompositeAccount(String id) {
        // الحساب المركب لا يملك فائدة مباشرة ولا رصيد أولي (رصيده هو مجموع أبنائه)
        super(id, 0, null);
    }

    public void addAccount(Account account) {
        childAccounts.add(account);
    }


    public List<Account> getChildAccounts() {
        return childAccounts;
    }

    @Override
    public double getBalance() {
        double total = 0;
        for (Account acc : childAccounts) {
            total += acc.getBalance();
        }
        return total;
    }

    @Override
    public void deposit(double amount) {
        // عند الإيداع في الحساب الرئيسي، يتم توزيعه بالتساوي (مثال لسياسة الشركة)
        if (!childAccounts.isEmpty()) {
            double splitAmount = amount / childAccounts.size();
            for (Account acc : childAccounts) {
                acc.deposit(splitAmount);
            }
            notifyObservers("Distributed Deposit of " + amount + " to children accounts.");
        } else {
            System.out.println("Cannot deposit: No child accounts linked.");
        }
    }

    // السحب غير مسموح من الحساب الرئيسي مباشرة في هذا السيناريو، يجب السحب من الأفرع
    @Override
    public void withdraw(double amount) {
        System.out.println("Cannot withdraw from Composite Account directly. Withdraw from sub-accounts.");
    }
}