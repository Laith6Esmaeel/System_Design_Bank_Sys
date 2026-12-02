//
//
//
//package com.bankapp;
//
//import ui.LoginFrame;
//import javax.swing.SwingUtilities;
//import javax.swing.UIManager;
//
//public class Main {
//    public static void main(String[] args) {
//        SwingUtilities.invokeLater(() -> {
//            try {
//                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//
//            // البداية من شاشة تسجيل الدخول
//            LoginFrame loginFrame = new LoginFrame();
//            loginFrame.setVisible(true);
//        });
//    }
//}

package com.bankapp;

import service.AuthService;
import service.BankService;
import ui.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {

        // 🔥 إضافة عملية الحفظ التلقائي عند الإغلاق 🔥
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("🔄 Saving data before exit...");
            // حفظ بيانات المستخدمين
            AuthService.getInstance().save();
            // حفظ بيانات البنك
            BankService.getInstance().saveData();
            System.out.println("✅ All data saved. Goodbye!");
        }));

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}

            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
