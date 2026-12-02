package model.chain;

import model.transaction.Transaction;
import service.BankService;

public class ManagerApproval extends Approver {

    @Override
    public String processRequest(Transaction tx, BankService service) {

        service.addToPending(tx);

        return "⚠️ Pending Manager Approval: Amount (" + tx.getAmount() + ") is too high.";
    }
}
