//package model.transaction;
//
//import model.account.Account;
//
//public class Withdraw extends Transaction {
//    private Account targetAccount;
//
//    public Withdraw(Account targetAccount, double amount) {
//        super(amount);
//        this.targetAccount = targetAccount;
//        this.description = "WITHDRAW form " + targetAccount.getAccountNumber();
//    }
//
//    @Override
//    public void execute() {
//        // الحساب سيتأكد من الرصيد وحالة الحساب (Active/Frozen)
//        targetAccount.withdraw(amount);
//        System.out.println("Transaction Executed: " + this.description);
//    }
//}

package model.transaction;

import model.account.Account;

public class Withdraw extends Transaction {
    private Account targetAccount;

    public Withdraw(Account targetAccount, double amount) {
        super(amount);
        this.targetAccount = targetAccount;
        this.description = "WITHDRAW from " + targetAccount.getAccountNumber();
    }

    @Override
    public void execute() {
        System.out.println("DEBUG: Executing Withdraw Transaction...");


        targetAccount.withdraw(this.amount);
    }
    @Override
    public void undo() {
        if (!isReversed) {
            System.out.println("UNDOING Withdraw...");
            // عكس السحب هو إيداع
            targetAccount.deposit(amount);

            this.description += " (UNDO)";
            this.isReversed = true;
        }
    }

}