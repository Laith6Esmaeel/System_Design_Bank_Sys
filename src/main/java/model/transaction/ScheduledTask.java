package model.transaction;

import model.account.Account;

public class ScheduledTask {
    private String id;
    private Account sourceAccount;
    private Account destinationAccount;
    private double amount;
    private int intervalSeconds; // كل كم ثانية تتكرر
    private int remainingInstallments; // كم قسط باقي
    private long nextExecutionTime; // متى التنفيذ القادم

    public ScheduledTask(Account source, Account dest, double amount, int intervalSeconds, int count) {
        this.sourceAccount = source;
        this.destinationAccount = dest;
        this.amount = amount;
        this.intervalSeconds = intervalSeconds;
        this.remainingInstallments = count;
        // التنفيذ القادم بعد الفترة المحددة من الآن
        this.nextExecutionTime = System.currentTimeMillis() + (intervalSeconds * 1000L);
    }

    public boolean isDue() {
        return System.currentTimeMillis() >= nextExecutionTime;
    }

    public void executeAndReschedule() {
        this.remainingInstallments--;
        this.nextExecutionTime = System.currentTimeMillis() + (intervalSeconds * 1000L);
    }

    public boolean isFinished() {
        return remainingInstallments <= 0;
    }

    // Getters
    public Account getSource() { return sourceAccount; }
    public Account getDest() { return destinationAccount; }
    public double getAmount() { return amount; }
    public int getRemaining() { return remainingInstallments; }
}