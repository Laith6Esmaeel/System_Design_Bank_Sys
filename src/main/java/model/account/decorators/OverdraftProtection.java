package model.account.decorators;

import model.account.Account;

public class OverdraftProtection extends AccountDecorator {
    private double overdraftLimit;

    public OverdraftProtection(Account account, double limit) {
        super(account);
        this.overdraftLimit = limit;
    }

    @Override
    public void withdraw(double amount) {
        double currentBalance = decoratedAccount.getBalance();

        if (currentBalance >= amount) {
            // رصيد كافي - عملية طبيعية
            decoratedAccount.withdraw(amount);
        } else if ((currentBalance + overdraftLimit) >= amount) {
            // الرصيد غير كافي، لكن حد السحب المكشوف يغطي
            double deficit = amount - currentBalance; // المبلغ الناقص

            // تصفير الرصيد الأساسي
            // ملاحظة: هنا نحتاج الوصول لـ setBalance أو عمل withdraw للموجود
            decoratedAccount.withdraw(currentBalance);

            System.out.println(" Overdraft Protection Activated! Used: " + deficit);
            // في الواقع يتم تسجيل هذا كدين، للتبسيط سنطبع رسالة فقط
        } else {
            System.out.println(" Overdraft Limit Exceeded!");
            throw new IllegalArgumentException("Overdraft Limit Exceeded");
        }
    }

    @Override
    public String getStateName() {
        return decoratedAccount.getStateName() + " + Overdraft";
    }
}