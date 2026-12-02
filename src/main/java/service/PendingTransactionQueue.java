package service;

import model.transaction.Transaction;
import java.util.LinkedList;
import java.util.Queue;

public class PendingTransactionQueue {

    private static PendingTransactionQueue instance;

    private final Queue<Transaction> tellerQueue = new LinkedList<>();
    private final Queue<Transaction> managerQueue = new LinkedList<>();

    private PendingTransactionQueue() {}

    public static synchronized PendingTransactionQueue getInstance() {
        if (instance == null) {
            instance = new PendingTransactionQueue();
        }
        return instance;
    }

    public void addForTeller(Transaction tx) {
        tellerQueue.add(tx);
    }

    public void addForManager(Transaction tx) {
        managerQueue.add(tx);
    }

    public Queue<Transaction> getTellerQueue() {
        return tellerQueue;
    }

    public Queue<Transaction> getManagerQueue() {
        return managerQueue;
    }


}
