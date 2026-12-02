package model.transaction;

import model.account.Account;

public class Transfer extends Transaction {
    private Account sourceAccount;
    private Account destinationAccount;

    public Transfer(Account sourceAccount, Account destinationAccount, double amount) {
        super(amount);
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.description = String.format("TRANSFER from %s to %s",
                sourceAccount.getAccountNumber(), destinationAccount.getAccountNumber());
    }

    @Override
    public void execute() {
        // 1. التحقق من إمكانية السحب
        if (sourceAccount.getBalance() >= amount) {
            // تنفيذ السحب
            sourceAccount.withdraw(amount);
            // تنفيذ الإيداع
            destinationAccount.deposit(amount);
            System.out.println("Transaction Executed: " + this.description);
        } else {
            System.out.println("Transaction Failed: Insufficient funds for Transfer.");
        }
    }
    @Override
    public void undo() {
        if (!isReversed) {
            System.out.println("UNDOING Transfer...");
            // عكس التحويل (من المصدر للهدف) هو (من الهدف للمصدر)
            // 1. نسحب من المستلم
            destinationAccount.withdraw(amount);
            // 2. نعيد للمرسل
            sourceAccount.deposit(amount);

            this.description += " (UNDO)";
            this.isReversed = true;
        }
    }

}