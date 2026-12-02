package service;

import model.account.*;
import model.account.decorators.OverdraftProtection;
import model.chain.Approver;
import model.chain.AutoApproval;
import model.chain.ManagerApproval;
import model.chain.TellerApproval;
import model.strategy.*;
import model.transaction.*;
import model.observer.NotificationService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.transaction.ScheduledTask;
import model.user.User;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.*;


public class BankService {
    private Map<String, Account> accounts = new ConcurrentHashMap<>();

    private List<Transaction> pendingTransactions = new CopyOnWriteArrayList<>();
    private ExecutorService executor = Executors.newFixedThreadPool(20);

    private NotificationService notificationService;
    private final double AUTO_APPROVAL_LIMIT = 10000.0;
    private CopyOnWriteArrayList<ScheduledTask> scheduledTasks = new CopyOnWriteArrayList<>();

    private java.util.function.Consumer<String> logCallback;
    private List<Transaction> transactionHistory = new ArrayList<>();
    private ReportService reportService;
    private Approver approvalChain;
    private static BankService instance;
    private final String FILE_NAME = "bank_data.dat";


    private BankService() {
        this.notificationService = new NotificationService();
        this.reportService = new ReportService();

        loadData();

        buildApprovalChain();
        startScheduler();
    }
    public BankService(NotificationService mockNotification, ReportService mockReport) {
        this.notificationService = mockNotification;
        this.reportService = mockReport;


        buildApprovalChain();
    }

    public void runPerformanceTest(int numberOfTransactions, Runnable onComplete) {
        // تشغيل عملية في الخلفية لكي لا تتجمد الواجهة
        new Thread(() -> {
            System.out.println("🚀 Starting Stress Test: " + numberOfTransactions + " transactions...");
            long startTime = System.currentTimeMillis();

            // قائمة المهام المستقبلية
            List<Future<?>> futures = new ArrayList<>();

            // إنشاء حساب وهمي للاختبار لتجنب الأخطاء
            String testAccId = "STRESS-TEST-ACC";
            if (!accounts.containsKey(testAccId)) {
                accounts.put(testAccId, new SavingsAccount(testAccId, 1000000, new SavingsInterestStrategy()));
            }
            Account testAccount = accounts.get(testAccId);

            // إطلاق 100+ عملية في نفس اللحظة
            for (int i = 0; i < numberOfTransactions; i++) {
                // نطلب من الـ Executor تنفيذ هذه المهمة
                Future<?> future = executor.submit(() -> {
                    // عملية سحب عشوائية صغيرة لا تحتاج مدير
                    Transaction tx = new Withdraw(testAccount, 10.0);
                    // استدعاء مباشر للتنفيذ لتجاوز السلسلة وتسريع الضغط
                    // أو استخدم requestTransaction لتجربة النظام كاملاً
                    requestTransaction(tx);
                });
                futures.add(future);
            }

            // انتظار انتهاء جميع العمليات
            for (Future<?> f : futures) {
                try { f.get(); } catch (Exception e) { e.printStackTrace(); }
            }

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            String report = String.format("✅ Performance Test Finished!\n" +
                            "• Transactions: %d\n" +
                            "• Time Taken: %d ms\n" +
                            "• Speed: %.2f tx/sec",
                    numberOfTransactions, duration, (numberOfTransactions / (duration / 1000.0)));

            System.out.println(report);

            // إرسال التقرير للواجهة
            if (onComplete != null) onComplete.run();
            if (notificationService != null) notificationService.update(report);

        }).start();
    }
    private void loadData() {
        Object data = util.DataManager.load(FILE_NAME);
        if (data != null && data instanceof BankDataWrapper) {
            BankDataWrapper wrapper = (BankDataWrapper) data;
            this.accounts = wrapper.accounts;
            this.transactionHistory = wrapper.history;
            this.pendingTransactions = wrapper.pending;

            for (Account acc : accounts.values()) {
                acc.attach(this.notificationService);

                if (acc instanceof model.account.CompositeAccount) {
                    for (Account child : ((model.account.CompositeAccount) acc).getChildAccounts()) {
                        child.attach(this.notificationService);
                    }
                }
            }
            System.out.println("✅ Bank Data loaded successfully.");
        }
    }

    // دالة الحفظ (سنناديها عند إغلاق البرنامج)
    public void saveData() {
        BankDataWrapper wrapper = new BankDataWrapper(accounts, transactionHistory, pendingTransactions);
        util.DataManager.save(wrapper, FILE_NAME);
    }
    public static synchronized BankService getInstance() {
        if (instance == null) {
            instance = new BankService();
        }
        return instance;
    }

    private void buildApprovalChain() {
        Approver auto = new AutoApproval();
        Approver teller = new TellerApproval();
        Approver manager = new ManagerApproval();

        auto.setNext(teller);
        teller.setNext(manager);

        this.approvalChain = auto;
    }

    public void addToHistory(Transaction tx) {
        transactionHistory.add(tx);
    }

    public void addToPending(Transaction tx) {
        pendingTransactions.add(tx);
    }
    public void setLogger(java.util.function.Consumer<String> logger) {
        this.logCallback = logger;
    }
    public String generateReport(String type) {
        if (type.equals("DAILY")) {
            return reportService.generateDailyReport(getFullHistory());
        } else {
            return reportService.generateMonthlyReport(getFullHistory());
        }
    }

    // دالة إضافة عملية مجدولة
    public void schedulePayment(String fromId, String toId, double amount, int intervalSec, int count) {
        Account src = accounts.get(fromId);
        Account dst = (toId != null && !toId.isEmpty()) ? accounts.get(toId) : null;

        if (src != null) {
            ScheduledTask task = new ScheduledTask(src, dst, amount, intervalSec, count);
            scheduledTasks.add(task);
            System.out.println("Scheduled task added for " + fromId);
        }
    }

    // المحرك الخلفي (Background Thread)
    private void startScheduler() {
        Thread schedulerThread = new Thread(() -> {
            while (true) {
                try {
                    long now = System.currentTimeMillis();

                    for (ScheduledTask task : scheduledTasks) {
                        if (task.isDue()) {
                            // 1. إنشاء وتنفيذ العملية
                            Transaction tx;
                            if (task.getDest() != null) {
                                tx = new Transfer(task.getSource(), task.getDest(), task.getAmount());
                            } else {
                                tx = new Withdraw(task.getSource(), task.getAmount());
                            }

                            // تنفيذ
                            String result = requestTransaction(tx);

                            // تحديث الحالة
                            task.executeAndReschedule();

                            // إرسال تنبيه للواجهة
                            if (logCallback != null) {
                                logCallback.accept("⏰ Auto-Payment Executed: " + task.getAmount() +
                                        " | Remaining: " + task.getRemaining() + " | Result: " + result);
                            }

                            // حذف المهمة إذا انتهت
                            if (task.isFinished()) {
                                scheduledTasks.remove(task);
                                if (logCallback != null) logCallback.accept("✅ Installments Finished for account " + task.getSource().getAccountNumber());
                            }
                        }
                    }

                    Thread.sleep(1000); // فحص كل ثانية
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
        schedulerThread.setDaemon(true); // لكي يغلق عند إغلاق البرنامج
        schedulerThread.start();
    }



    public String applyInterest(String accountId) {
        Account acc = accounts.get(accountId);
        if (acc == null) return "Account not found";

        double interest = acc.calculateInterest();

        if (acc instanceof LoanAccount) {
            // في القرض، الفائدة تزيد الدين
            acc.withdraw(interest);
            return "Interest applied (Debt Increased): " + interest;
        } else {
            // في الحسابات العادية، الفائدة تزيد الرصيد
            acc.deposit(interest);
            return "Interest applied (Balance Increased): " + interest;
        }
    }

public void addOverdraftFeature(String accountId, double limit) {
    Account original = accounts.get(accountId);
    if (original != null) {
        // 1. إنشاء الديكوريتور
        Account decorated = new OverdraftProtection(original, limit);

        // 2.  إعادة ربط الإشعار بالحساب الجديد المغلف
        decorated.attach(this.notificationService);

        // 3. تحديث القائمة
        accounts.put(accountId, decorated);
        System.out.println("Overdraft added + Observer re-attached to " + accountId);
    }
}
    public String undoTransaction(String txId) {
        // البحث عن العملية في الأرشيف
        for (Transaction tx : transactionHistory) {
            if (tx.getTransactionId().equals(txId)) {

                if (tx.isReversed()) {
                    return "❌ Error: Transaction already reversed!";
                }

                try {
                    // تنفيذ التراجع
                    tx.undo();
                    // حفظ التغييرات فوراً (إذا كنت تستخدم نظام الملفات)
                    saveData();
                    return "✅ Success: Transaction reversed.";
                } catch (Exception e) {
                    return "❌ Error during undo: " + e.getMessage();
                }
            }
        }
        return "❌ Error: Transaction ID not found.";
    }

public Account createAccount(User user, String type, String id, double initialBalance) {

    // 1. الشرط الجديد: هل المستخدم لديه حساب سابقاً؟
    if (user.getLinkedAccountId() != null) {
        throw new IllegalStateException("⛔ Policy Violation: User already has an account (" + user.getLinkedAccountId() + ")");
    }
    if (accounts.containsKey(id)) {
        throw new IllegalArgumentException("Account ID already exists!");
    }
    Account account = null;
    if (type.equalsIgnoreCase("SAVINGS")) {
        account = new SavingsAccount(id, initialBalance, new SavingsInterestStrategy());
    }

    if (type.equalsIgnoreCase("INVESTMENT")) {
        account = new InvestmentAccount(id, initialBalance, new InvestmentInterestStrategy());
    }
    if (type.equalsIgnoreCase("CURRENT")) {
        account = new CurrentAccount(id, initialBalance, new CurrentInterestStrategy());
    }
    if (type.equalsIgnoreCase("LOAN")) {
        account = new LoanAccount(id, initialBalance, new LoanInterestStrategy());
    }


    if (account != null) {
        account.attach(this.notificationService);
        accounts.put(id, account);

        // 2. ربط الحساب بالمستخدم
        user.setLinkedAccountId(id);
        System.out.println("Account " + id + " linked to User " + user.getUsername());
    }
    return account;
}

    // دالة  لجلب سجل عمليات حساب معين فقط (Filter)
    public List<Transaction> getAccountHistory(String accountId) {
        List<Transaction> filtered = new ArrayList<>();
        for (Transaction tx : transactionHistory) {

            if (tx.toString().contains(accountId)) {
                filtered.add(tx);
            }
        }
        return filtered;
    }


    public Account getAccount(String id) {
        return accounts.get(id);
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    public String requestTransaction(Transaction tx) {

        if (tx instanceof Deposit) {
            try {
                tx.execute();
                addToHistory(tx);
                return "✅ Deposit Successful.";
            } catch (Exception e) {
                return "❌ Deposit Error: " + e.getMessage();
            }
        }


        return approvalChain.processRequest(tx, this);
    }

    //  إنشاء حساب مركب (شركة/عائلة)
    public void createCompositeAccount(String id) {
        if (accounts.containsKey(id)) {
            throw new IllegalArgumentException("Account ID already exists!");
        }
        CompositeAccount composite = new CompositeAccount(id);
        composite.attach(notificationService);
        accounts.put(id, composite);
    }

    //  ربط حساب فرعي بحساب رئيسي
    public void linkAccounts(String parentId, String childId) {
        Account parent = accounts.get(parentId);
        Account child = accounts.get(childId);

        if (parent instanceof CompositeAccount && child != null) {
            ((CompositeAccount) parent).addAccount(child);
        } else {
            throw new IllegalArgumentException("Invalid Parent or Child Account ID");
        }
    }

    //  تغيير حالة الحساب (State Pattern)
    public String updateAccountState(String accountId, String action) {
        Account acc = accounts.get(accountId);
        if (acc == null) return "Account not found.";

        switch (action) {
            case "FREEZE":
                acc.state.freeze(acc);
                return "Account " + accountId + " is now FROZEN.";
            case "ACTIVATE":
                acc.state.activate(acc);
                return "Account " + accountId + " is now ACTIVE.";
            case "CLOSE":
                acc.state.close(acc);
                return "Account " + accountId + " is now CLOSED (Permanent).";
            default:
                return "Unknown action.";
        }
    }
    public List<Transaction> getPendingTransactions() {
        return pendingTransactions;
    }

    public void approveTransaction(Transaction tx) {
        tx.execute(); // تنفيذ العملية المؤجلة
        pendingTransactions.remove(tx);
        transactionHistory.add(tx); //   حفظ في الأرشيف بعد موافقة المدير
    }

    public void rejectTransaction(Transaction tx) {
        pendingTransactions.remove(tx);
    }
    //  دالة لاسترجاع السجل (مثلاً لعمل تقرير)
    public List<Transaction> getFullHistory() {
        return transactionHistory;
    }

    // Getter للوصول لخدمة الإشعارات
    public NotificationService getNotificationService() {
        return (NotificationService) this.notificationService;
    }

    //ADAPTER
    public String payBill(String accountId, double amount, PaymentGateway gateway) {
        Account sourceAccount = getAccount(accountId);
        if (sourceAccount == null) {
            return "❌ Account not found.";
        }

        if (sourceAccount.getBalance() < amount) {
            return "❌ Insufficient funds to pay bill.";
        }

        try {
            sourceAccount.withdraw(amount);

            gateway.processPayment(sourceAccount, amount);

            addToHistory(new Withdraw(sourceAccount, amount));

            saveData();
            return "✅ Bill Paid Successfully via external gateway.";

        } catch (Exception e) {

            sourceAccount.deposit(amount);
            return "❌ Payment Failed: " + e.getMessage();
        }
    }
}
class BankDataWrapper implements java.io.Serializable {
    public java.util.Map<String, model.account.Account> accounts;
    public java.util.List<model.transaction.Transaction> history;
    public java.util.List<model.transaction.Transaction> pending;

    public BankDataWrapper(java.util.Map<String, model.account.Account> a,
                           java.util.List<model.transaction.Transaction> h,
                           java.util.List<model.transaction.Transaction> p) {
        this.accounts = a;
        this.history = h;
        this.pending = p;
    }
}
