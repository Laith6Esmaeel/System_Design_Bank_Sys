
package model.chain;

import model.transaction.Transaction;
import service.BankService;

public class AutoApproval extends Approver {
    private final double LIMIT = 5000.0;

    @Override
    public String processRequest(Transaction tx, BankService service) {
        if (tx.getAmount() <= LIMIT) {
            // المبلغ صغير، نفذ فوراً
            try {
                tx.execute();
                service.addToHistory(tx); // إضافة للأرشيف
                return "✅ Auto-Approved: Transaction executed immediately.";
            } catch (Exception e) {
                return "❌ Error: " + e.getMessage();
            }
        } else if (nextApprover != null) {
            // المبلغ أكبر، مرر للصراف
            return nextApprover.processRequest(tx, service);
        }
        return "❌ Request Rejected: No handler found.";
    }
}
