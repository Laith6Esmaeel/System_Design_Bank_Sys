
package model.chain;

import model.transaction.Transaction;
import service.BankService;

public abstract class Approver {
    protected Approver nextApprover;

    public void setNext(Approver nextApprover) {
        this.nextApprover = nextApprover;
    }

    public abstract String processRequest(Transaction tx, BankService service);
}
