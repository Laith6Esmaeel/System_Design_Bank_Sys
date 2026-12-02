
package model.chain;

import model.transaction.Transaction;
import service.BankService;

public class TellerApproval extends Approver {
    private final double LIMIT = 10000.0;

    @Override
    public String processRequest(Transaction tx, BankService service) {
        if (tx.getAmount() <= LIMIT) {
            // المبلغ ضمن صلاحية الصراف، نفذ فوراً
            try {
                tx.execute();
                service.addToHistory(tx);
                return "✅ Teller Approved: Transaction executed.";
            } catch (Exception e) {
                return "❌ Error: " + e.getMessage();
            }
        } else if (nextApprover != null) {
            // المبلغ كبير جداً، مرر للمدير
            return nextApprover.processRequest(tx, service);
        }
        return "❌ Request Rejected.";
    }
}
