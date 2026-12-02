package model.transaction;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

// Command Pattern
public abstract class Transaction implements Serializable {
    protected String transactionId;
    protected Date timestamp;
    protected double amount;
    protected String description;
    protected boolean isReversed = false;

    public Transaction(double amount) {
        this.transactionId = UUID.randomUUID().toString();
        this.timestamp = new Date();
        this.amount = amount;
    }

    public abstract void execute();
    public abstract void undo();

    // Getters
    public String getTransactionId() { return transactionId; }
    public Date getTimestamp() { return timestamp; }
    public double getAmount() { return amount; }
    public boolean isReversed() { return isReversed; }



    @Override
    public String toString() {
        String status = isReversed ? "[REVERSED] " : "";
        return String.format("%s[%s] %s: $%.2f", status, timestamp, description, amount);
    }
}