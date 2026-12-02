package ui;

import model.account.Account;
import model.account.CompositeAccount;
import model.transaction.*;
import model.user.Role;
import model.user.User;
import service.BankService;
import service.ExternalPaymentSystem;
import service.PaymentAdapter;
import service.PaymentGateway;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;


public class MainFrame extends JFrame {
    private BankService bankService;
    private User currentUser;

    // --- UI Components ---

    // Customer Tab Components
    private JComboBox<String> accountSelector;
    private JComboBox<String> targetAccountSelector;
    private JTextField amountField;
    private JTextArea logArea;
    private JLabel balanceLabel;
    private JLabel stateLabel;
    private JTextArea groupMembersArea;

    // Control Components to Disable/Enable based on account ownership
    private JButton createBtn;
    private JTextField idField;
    private JPanel createPanel;

    // Notification Components
    private DefaultListModel<String> notificationListModel;
    private JTextArea emailInboxArea;

    // Admin & Mgmt Components
    private DefaultTableModel pendingTableModel;
    private JTable pendingTable;
    private DefaultTableModel historyTableModel;
    private JTable historyTable;

    private JComboBox<String> mgmtSelector;
    private JComboBox<String> parentBox;
    private JComboBox<String> childBox;

    // Schedule Components
    private JTextField intervalField;
    private JTextField countField;

    // Runnable to refresh UI data
    private Runnable refreshLists;

    public MainFrame(User user) {
        this.currentUser = user;
        this.bankService = BankService.getInstance();
        initUI();
    }

    private void initUI() {
        setTitle("Enterprise Banking System - Logged in as: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        setSize(1280, 900);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- 1. Setup Callbacks (Notifications & Logs) ---
        bankService.getNotificationService().setCallbacks(
                msg -> SwingUtilities.invokeLater(() -> {
                    // Save to user history logic is handled in BankService/User model,
                    // here we display it live.
                    if (currentUser.getMyNotifications() != null) {
                        currentUser.addNotification(msg);
                    }
                    if (notificationListModel != null) notificationListModel.add(0, msg);
                }),
                emailBody -> SwingUtilities.invokeLater(() -> {
                    if (emailInboxArea != null) {
                        emailInboxArea.append(emailBody + "\n");
                        emailInboxArea.setCaretPosition(emailInboxArea.getDocument().getLength());
                    }
                })
        );

        bankService.setLogger(msg -> SwingUtilities.invokeLater(() -> {
            log("⚙️ " + msg);
            updateAccountUI();
        }));

        JTabbedPane tabbedPane = new JTabbedPane();

        // =================================================================================
// TAB 1: CUSTOMER BANKING (Visible to ALL)
// =================================================================================
        JPanel customerRoot = new JPanel(new BorderLayout());

// --- LEFT: Operations ---
        JPanel leftPanel = new JPanel(new BorderLayout());

// Top: Create & Info
        JPanel topContainer = new JPanel(new BorderLayout());
        createPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        createPanel.setBorder(BorderFactory.createTitledBorder("Create Account (Limit: 1 per User)"));
        idField = new JTextField(6);
        JTextField balanceField = new JTextField(6);
        String[] types = {"SAVINGS", "INVESTMENT", "CURRENT", "LOAN"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        createBtn = new JButton("Create");
        createPanel.add(new JLabel("ID:")); createPanel.add(idField);
        createPanel.add(new JLabel("Bal:")); createPanel.add(balanceField);
        createPanel.add(typeBox); createPanel.add(createBtn);

        JPanel infoPanel = new JPanel(new GridLayout(3, 1));
        infoPanel.setPreferredSize(new Dimension(250, 100));
        infoPanel.setBorder(BorderFactory.createTitledBorder("My Status"));
        balanceLabel = new JLabel("💰 Bal: ---");
        stateLabel = new JLabel("Stat: ---");
        balanceLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        groupMembersArea = new JTextArea(2, 20);
        groupMembersArea.setEditable(false);
        groupMembersArea.setBackground(new Color(245, 245, 245));

        infoPanel.add(balanceLabel); infoPanel.add(stateLabel); infoPanel.add(new JScrollPane(groupMembersArea));

        topContainer.add(createPanel, BorderLayout.CENTER);
        topContainer.add(infoPanel, BorderLayout.EAST);

// Center: Operations
// 🔥 Updated to 6 rows to accommodate the new panel
        JPanel operationsPanel = new JPanel(new GridLayout(6, 1, 5, 5));
        operationsPanel.setBorder(BorderFactory.createTitledBorder("Operations"));

// Row 1
        JPanel selectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        accountSelector = new JComboBox<>();
        accountSelector.setPreferredSize(new Dimension(150, 25));
        selectPanel.add(new JLabel("👉 My Account:")); selectPanel.add(accountSelector);

// Row 2
        JPanel amountPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        amountField = new JTextField(10);
        amountPanel.add(new JLabel("💲 Amount:")); amountPanel.add(amountField);

// Row 3
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton depositBtn = new JButton("Deposit");
        JButton withdrawBtn = new JButton("Withdraw");
        btnPanel.add(depositBtn); btnPanel.add(withdrawBtn);

// Row 4
        JPanel transferPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        targetAccountSelector = new JComboBox<>();
        targetAccountSelector.setPreferredSize(new Dimension(150, 25));
        JButton transferBtn = new JButton("Transfer To >>");
        transferPanel.add(new JLabel("To:")); transferPanel.add(targetAccountSelector); transferPanel.add(transferBtn);

// Row 5
        JPanel schedulePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        schedulePanel.setBorder(BorderFactory.createTitledBorder("Auto-Pay"));
        intervalField = new JTextField("5", 3);
        countField = new JTextField("3", 3);
        JButton scheduleBtn = new JButton("Start ⏰");
        schedulePanel.add(new JLabel("Sec:")); schedulePanel.add(intervalField);
        schedulePanel.add(new JLabel("Cnt:")); schedulePanel.add(countField);
        schedulePanel.add(scheduleBtn);

// 🔥 Row 6: New External Bill Payment Panel 🔥
        JPanel billPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        billPanel.setBorder(BorderFactory.createTitledBorder("External Payments (Adapter Pattern)"));
        billPanel.setBackground(new Color(255, 245, 230)); // Light orange background

// Note: Ensure createButton() helper method exists in your MainFrame
        JButton payBillBtn = createButton("Pay Utility Bill 🔌", new Color(255, 152, 0), Color.WHITE);
        billPanel.add(payBillBtn);

// Add all rows to the operations panel
        operationsPanel.add(selectPanel);
        operationsPanel.add(amountPanel);
        operationsPanel.add(btnPanel);
        operationsPanel.add(transferPanel);
        operationsPanel.add(schedulePanel);
        operationsPanel.add(billPanel);

        leftPanel.add(topContainer, BorderLayout.NORTH);
        leftPanel.add(operationsPanel, BorderLayout.CENTER);

// --- RIGHT: Notifications ---
        JPanel rightPanel = new JPanel(new GridLayout(2, 1));
        rightPanel.setPreferredSize(new Dimension(320, 0));

        notificationListModel = new DefaultListModel<>();
        JList<String> notificationList = new JList<>(notificationListModel);
        notificationList.setBackground(new Color(255, 255, 240));
        JScrollPane scrollList = new JScrollPane(notificationList);
        scrollList.setBorder(BorderFactory.createTitledBorder("🔔 My Alerts"));

        emailInboxArea = new JTextArea();
        emailInboxArea.setEditable(false);
        emailInboxArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        emailInboxArea.setBackground(new Color(240, 248, 255));
        JScrollPane scrollEmail = new JScrollPane(emailInboxArea);
        scrollEmail.setBorder(BorderFactory.createTitledBorder("📧 Emails"));

        rightPanel.add(scrollList);
        rightPanel.add(scrollEmail);

        customerRoot.add(leftPanel, BorderLayout.CENTER);
        customerRoot.add(rightPanel, BorderLayout.EAST);

        logArea = new JTextArea(6, 50);
        logArea.setEditable(false);
        customerRoot.add(new JScrollPane(logArea), BorderLayout.SOUTH);


        // =================================================================================
        // TAB 2: ADMIN DASHBOARD (Admin & Manager)
        // =================================================================================
        JPanel adminPanel = new JPanel(new BorderLayout());
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(350);

        // Top: Pending
        JPanel pendingPanel = new JPanel(new BorderLayout());
        pendingPanel.setBorder(BorderFactory.createTitledBorder("Pending Approvals"));
        String[] pendCols = {"Type", "Amount", "Details", "Status"};
        pendingTableModel = new DefaultTableModel(pendCols, 0);
        pendingTable = new JTable(pendingTableModel);

        JPanel adminAct = new JPanel();
        JButton approveBtn = new JButton("✅ Approve Selected");
        JButton refreshAdminBtn = new JButton("🔄 Refresh");
        JButton dailyRepBtn = new JButton("📄 Daily Report");
        JButton monthlyRepBtn = new JButton("📅 Monthly Report");

        JButton stressTestBtn = new JButton("🚀 Run Speed Test (500 Tx)");
        stressTestBtn.setBackground(new Color(100, 0, 200));
        stressTestBtn.setForeground(Color.WHITE);

        adminAct.add(refreshAdminBtn); adminAct.add(approveBtn);
        adminAct.add(new JSeparator(SwingConstants.VERTICAL));
        adminAct.add(dailyRepBtn); adminAct.add(monthlyRepBtn);
        adminAct.add(stressTestBtn);

        pendingPanel.add(new JScrollPane(pendingTable), BorderLayout.CENTER);
        pendingPanel.add(adminAct, BorderLayout.SOUTH);

        // Bottom: History
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createTitledBorder("Audit Log"));
        String[] histCols = {"Time", "ID", "Type", "Amount", "Details"};
        historyTableModel = new DefaultTableModel(histCols, 0);
        historyTable = new JTable(historyTableModel);
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(130);
        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);
/////////////
        JButton undoBtn = new JButton("↩️ Undo Selected Transaction");
        JPanel histBtnPnl = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        histBtnPnl.add(undoBtn);

        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        historyPanel.add(histBtnPnl, BorderLayout.SOUTH);
/////////////
        splitPane.setTopComponent(pendingPanel);
        splitPane.setBottomComponent(historyPanel);
        adminPanel.add(splitPane, BorderLayout.CENTER);


        // =================================================================================
        // TAB 3: MANAGEMENT (Admin Only)
        // =================================================================================
        JPanel mgmtPanel = new JPanel(new GridLayout(3, 1));

        JPanel p1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p1.setBorder(BorderFactory.createTitledBorder("Status"));
        mgmtSelector = new JComboBox<>();
        JButton b1 = new JButton("Freeze"), b2 = new JButton("Activate"), b3 = new JButton("Close"), b4 = new JButton("Interest %");
        p1.add(new JLabel("Acc:")); p1.add(mgmtSelector); p1.add(b1); p1.add(b2); p1.add(b3); p1.add(b4);

        JPanel p2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p2.setBorder(BorderFactory.createTitledBorder("Decorators"));
        JTextField limF = new JTextField("1000", 5);
        JButton b5 = new JButton("Add Overdraft");
        p2.add(new JLabel("Limit:")); p2.add(limF); p2.add(b5);

        JPanel p3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p3.setBorder(BorderFactory.createTitledBorder("Groups"));
        JTextField grpF = new JTextField(8);
        JButton b6 = new JButton("New Group");
        parentBox = new JComboBox<>();
        childBox = new JComboBox<>();
        JButton b7 = new JButton("Link");
        p3.add(new JLabel("ID:")); p3.add(grpF); p3.add(b6);
        p3.add(new JSeparator(SwingConstants.VERTICAL));
        p3.add(new JLabel("Grp:")); p3.add(parentBox);
        p3.add(new JLabel("Child:")); p3.add(childBox); p3.add(b7);

        mgmtPanel.add(p1); mgmtPanel.add(p2); mgmtPanel.add(p3);


        // =================================================================================
        // ADD TABS BASED ON ROLE
        // =================================================================================
        tabbedPane.addTab("Banking Operations", customerRoot); // Everyone

        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.MANAGER) {
            tabbedPane.addTab("Admin Dashboard", adminPanel);
        }

        if (currentUser.getRole() == Role.ADMIN) {
            tabbedPane.addTab("Management", mgmtPanel);
        }

        // Logout Menu
        JMenuBar menuBar = new JMenuBar();
        JMenu userMenu = new JMenu("👤 " + currentUser.getUsername() + " [" + currentUser.getRole() + "]");
        JMenuItem logoutItem = new JMenuItem("Logout 🚪");
        logoutItem.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        userMenu.add(logoutItem);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(userMenu);
        setJMenuBar(menuBar);

        add(tabbedPane);


        // =================================================================================
        // LOGIC & LISTENERS
        // =================================================================================

        payBillBtn.addActionListener(e -> {
            String accountId = (String) accountSelector.getSelectedItem();
            String amountText = amountField.getText();

            if (accountId == null || amountText.isEmpty()) {
                showErr("Please select an account and enter an amount.");
                return;
            }

            try {
                double amount = Double.parseDouble(amountText);

                int confirm = JOptionPane.showConfirmDialog(this,
                        "Pay $" + amount + " for 'Utility Bill' from account " + accountId + "?\n(This will use an external payment system)",
                        "Confirm External Payment",
                        JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {

                    ExternalPaymentSystem legacySystem = new ExternalPaymentSystem();

                    PaymentGateway gatewayAdapter = new PaymentAdapter(legacySystem);

                    String result = bankService.payBill(accountId, amount, gatewayAdapter);

                    log(result);
                    updateAccountUI();
                }

            } catch (NumberFormatException ex) {
                showErr("Invalid amount format.");
            }
        });
        stressTestBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "This will execute 500 transactions instantly.\nContinue?",
                    "Performance Test", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                log("🚀 Starting Stress Test...");

                bankService.runPerformanceTest(500, () -> {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Performance Test Completed!\nCheck Logs.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        refreshLists.run();
                    });
                });
            }
        });
        undoBtn.addActionListener(e -> {
            int row = historyTable.getSelectedRow();
            if (row >= 0) {


                java.util.List<Transaction> list = bankService.getFullHistory();
                if (row < list.size()) {
                    Transaction tx = list.get(row);

                    int confirm = JOptionPane.showConfirmDialog(this,
                            "Are you sure you want to UNDO this transaction?\n" + tx.toString(),
                            "Confirm Undo", JOptionPane.YES_NO_OPTION);

                    if (confirm == JOptionPane.YES_OPTION) {
                        String result = bankService.undoTransaction(tx.getTransactionId());
                        log(result);
                        refreshAdminBtn.doClick();
                        updateAccountUI();
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a transaction from the history table.");
            }
        });
        refreshLists = () -> {
            Object currentSel = accountSelector.getSelectedItem();

            // 1. Clear All Lists
            accountSelector.removeAllItems();
            targetAccountSelector.removeAllItems();
            if(mgmtSelector != null) mgmtSelector.removeAllItems();
            if(parentBox != null) parentBox.removeAllItems();
            if(childBox != null) childBox.removeAllItems();

            // 2. Refill from Singleton Service
            for (Account acc : bankService.getAllAccounts()) {
                String id = acc.getAccountNumber();

                // Add to 'Target' list (anyone can transfer to anyone)
                targetAccountSelector.addItem(id);

                // Add to 'My Account' list:
                // IF Admin/Manager: Add ALL accounts
                // IF Customer: Add ONLY linked account
                if (currentUser.getRole() != Role.CUSTOMER) {
                    accountSelector.addItem(id);
                }

                // Admin management lists
                if(mgmtSelector != null) mgmtSelector.addItem(id);
                if(childBox != null) childBox.addItem(id);
                if(parentBox != null && acc instanceof CompositeAccount) parentBox.addItem(id);
            }

            // 3. Handle Linked Account for Customer
            String myAccId = currentUser.getLinkedAccountId();
            if (myAccId != null) {
                // If customer has an account, select it and disable create
                if (currentUser.getRole() == Role.CUSTOMER) {
                    // Ensure it's in the list
                    if (accountSelector.getItemCount() == 0) accountSelector.addItem(myAccId);
                    accountSelector.setSelectedItem(myAccId);

                    createBtn.setEnabled(false);
                    idField.setText("OWNED");
                    idField.setEnabled(false);
                    createPanel.setBorder(BorderFactory.createTitledBorder("Account Owned: " + myAccId));
                }
            } else {
                // If no account, enable create
                createBtn.setEnabled(true);
                idField.setEnabled(true);
                createPanel.setBorder(BorderFactory.createTitledBorder("Create Account (Limit: 1 per User)"));
            }

            // Restore selection if valid (for admins)
            if(currentSel != null && currentUser.getRole() != Role.CUSTOMER) {
                accountSelector.setSelectedItem(currentSel);
            }

            // 4. Load Saved Notifications for this User
            notificationListModel.clear();
            for (String msg : currentUser.getMyNotifications()) {
                notificationListModel.add(0, msg);
            }

            // 5. Update Admin Tables (if visible)
            if (pendingTableModel != null) {
                pendingTableModel.setRowCount(0);
                for (Transaction tx : bankService.getPendingTransactions()) {
                    pendingTableModel.addRow(new Object[]{tx.getClass().getSimpleName(), tx.getAmount(), tx.toString(), "PENDING"});
                }
            }

            if (historyTableModel != null) {
                historyTableModel.setRowCount(0);
                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
                for(Transaction tx : bankService.getFullHistory()) {
                    historyTableModel.addRow(new Object[]{sdf.format(tx.getTimestamp()), tx.getTransactionId().substring(0,6), tx.getClass().getSimpleName(), tx.getAmount(), tx.toString()});
                }
            }

            updateAccountUI();
        };

        // --- Event Listeners ---
        accountSelector.addActionListener(e -> updateAccountUI());

        createBtn.addActionListener(e -> {
            try {
                // Pass Current User to link account
                bankService.createAccount(currentUser, (String) typeBox.getSelectedItem(), idField.getText(), Double.parseDouble(balanceField.getText()));
                refreshLists.run();
                log("Created: " + idField.getText());
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        depositBtn.addActionListener(e -> { performTransaction("DEPOSIT", amountField); updateAccountUI(); });
        withdrawBtn.addActionListener(e -> { performTransaction("WITHDRAW", amountField); updateAccountUI(); });

        transferBtn.addActionListener(e -> {
            String f = (String) accountSelector.getSelectedItem();
            String t = (String) targetAccountSelector.getSelectedItem();
            if (f != null && t != null && !f.equals(t)) {
                try {
                    bankService.requestTransaction(new Transfer(bankService.getAccount(f), bankService.getAccount(t), Double.parseDouble(amountField.getText())));
                    updateAccountUI();
                } catch (Exception ex) { log("Error: " + ex.getMessage()); }
            }
        });

        scheduleBtn.addActionListener(e -> {
            String f = (String) accountSelector.getSelectedItem();
            if (f != null) {
                try {
                    String t = (targetAccountSelector.getSelectedItem() != null && !targetAccountSelector.getSelectedItem().equals(f)) ? (String) targetAccountSelector.getSelectedItem() : null;
                    bankService.schedulePayment(f, t, Double.parseDouble(amountField.getText()), Integer.parseInt(intervalField.getText()), Integer.parseInt(countField.getText()));
                    log("Scheduled.");
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
            }
        });

        // Admin Actions
        refreshAdminBtn.addActionListener(e -> refreshLists.run());

        approveBtn.addActionListener(e -> {
            int row = pendingTable.getSelectedRow();
            if (row >= 0 && row < bankService.getPendingTransactions().size()) {
                bankService.approveTransaction(bankService.getPendingTransactions().get(row));
                refreshLists.run(); // Update both tables
            }
        });

        dailyRepBtn.addActionListener(e -> showReport(bankService.generateReport("DAILY"), "Daily Report"));
        monthlyRepBtn.addActionListener(e -> showReport(bankService.generateReport("MONTHLY"), "Monthly Report"));

        // Mgmt Actions
        b1.addActionListener(e -> updateState("FREEZE"));
        b2.addActionListener(e -> updateState("ACTIVATE"));
        b3.addActionListener(e -> updateState("CLOSE"));
        b4.addActionListener(e -> { String id = (String) mgmtSelector.getSelectedItem(); if (id != null) { log(bankService.applyInterest(id)); updateAccountUI(); } });
        b5.addActionListener(e -> { try { bankService.addOverdraftFeature((String) mgmtSelector.getSelectedItem(), Double.parseDouble(limF.getText())); refreshLists.run(); log("Overdraft Added"); } catch (Exception ex) {} });
        b6.addActionListener(e -> { bankService.createCompositeAccount(grpF.getText()); refreshLists.run(); log("Grp Created"); });
        b7.addActionListener(e -> { bankService.linkAccounts((String) parentBox.getSelectedItem(), (String) childBox.getSelectedItem()); log("Linked"); updateAccountUI(); });

        // 🔥🔥🔥 LOAD DATA IMMEDIATELY 🔥🔥🔥
        SwingUtilities.invokeLater(refreshLists);
    }

    // --- Helpers ---
    private void showErr(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }

    private void updateAccountUI() {
        String id = (String) accountSelector.getSelectedItem();
        if (id != null) {
            Account acc = bankService.getAccount(id);
            if (acc != null) {
                balanceLabel.setText("💰 " + String.format("%.2f", acc.getBalance()));
                stateLabel.setText("Stat: " + acc.getStateName());
                stateLabel.setForeground(acc.getStateName().contains("FROZEN") ? Color.RED : Color.BLACK);

                if (groupMembersArea != null) {
                    groupMembersArea.setText("");
                    if (acc instanceof CompositeAccount) {
                        groupMembersArea.setText("MEMBERS:\n");
                        for (Account child : ((CompositeAccount) acc).getChildAccounts()) {
                            groupMembersArea.append("- " + child.getAccountNumber() + " (" + child.getBalance() + ")\n");
                        }
                    } else {
                        groupMembersArea.setText("Individual Account");
                    }
                }
            }
        } else {
            balanceLabel.setText("💰 ---");
            stateLabel.setText("Stat: ---");
        }
    }

    private void performTransaction(String type, JTextField f) {
        String id = (String) accountSelector.getSelectedItem();
        if (id != null) {
            try {
                Account acc = bankService.getAccount(id);
                bankService.requestTransaction(type.equals("DEPOSIT") ? new Deposit(acc, Double.parseDouble(f.getText())) : new Withdraw(acc, Double.parseDouble(f.getText())));
            } catch (Exception ex) { log("Error: " + ex.getMessage()); }
        }
    }
    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);

        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btn.setBackground(bg);
        btn.setForeground(fg);

        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.setBorder(new EmptyBorder(8, 15, 8, 15));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg);
            }
        });

        return btn;
    }
    private void updateState(String act) {
        String id = (String) mgmtSelector.getSelectedItem();
        if (id != null) { log(bankService.updateAccountState(id, act)); updateAccountUI(); }
    }

    private void showReport(String content, String title) {
        JTextArea ta = new JTextArea(content);
        ta.setEditable(false);
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(500, 400));
        JOptionPane.showMessageDialog(this, sp, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void log(String s) {
        if (logArea != null) {
            logArea.append(s + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        }
    }
}
