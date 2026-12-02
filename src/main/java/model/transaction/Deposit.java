//package model.transaction;
//
//import model.account.Account;
//
//public class Deposit extends Transaction {
//    private Account targetAccount;
//
//    public Deposit(Account targetAccount, double amount) {
//        super(amount);
//        this.targetAccount = targetAccount;
//        this.description = "DEPOSIT to " + targetAccount.getAccountNumber();
//    }
//
//    @Override
//    public void execute() {
//        // نستخدم دوال الحساب الموجودة سابقاً والتي تطبق State Pattern
//        targetAccount.deposit(amount);
//        System.out.println("Transaction Executed: " + this.description);
//    }
//}

package model.transaction;

import model.account.Account;

public class Deposit extends Transaction {
    private Account targetAccount;

    public Deposit(Account targetAccount, double amount) {
        super(amount);
        this.targetAccount = targetAccount;
        this.description = "DEPOSIT to " + targetAccount.getAccountNumber();
    }

    @Override
    public void execute() {
        System.out.println("DEBUG: Executing Deposit Transaction...");

        targetAccount.deposit(this.amount);
    }
    @Override
    public void undo() {
        if (!isReversed) {
            System.out.println("UNDOING Deposit...");
            targetAccount.withdraw(amount);

            this.description += " (UNDO)";
            this.isReversed = true;
        }
    }

}