//package model.observer;
//
//
//
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//import java.util.function.Consumer;
//
//public class NotificationService implements Observer {
//    @Override
//    public void update(String message) {
//        String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
//
//        // 1. In-App Notification (تنبيه سريع)
//        if (inAppCallback != null) {
//            inAppCallback.accept("🔔 [" + timestamp + "] " + message);
//        }
//
//        // 2. Email Notification (محاكاة إيميل رسمي)
//        if (emailCallback != null) {
//            String emailBody = formatEmail(message, timestamp);
//            emailCallback.accept(emailBody);
//        }
//
//        // Log to console as backup
//        System.out.println("Notification sent: " + message);
//    }
//
//    private String formatEmail(String msg, String time) {
//        return "========================================\n" +
//                "📧 FROM: no-reply@bank-system.com\n" +
//                "🕒 SENT: " + time + "\n" +
//                "📋 SUBJECT: Account Activity Alert\n" +
//                "----------------------------------------\n" +
//                "Dear Customer,\n\n" +
//                msg + "\n\n" +
//                "Thank you for banking with us.\n" +
//                "========================================\n";
//    }
//
//    private Consumer<String> inAppCallback;
//    private Consumer<String> emailCallback;
//
//    // لربط الواجهة بهذه الخدمة
//    public void setCallbacks(Consumer<String> inApp, Consumer<String> email) {
//        this.inAppCallback = inApp;
//        this.emailCallback = email;
//    }
//}



package model.observer;

import java.util.function.Consumer;

public class NotificationService implements Observer {

    private Consumer<String> inAppCallback;
    private Consumer<String> emailCallback;

    public void setCallbacks(Consumer<String> inApp, Consumer<String> email) {
        this.inAppCallback = inApp;
        this.emailCallback = email;
        System.out.println("✅ Notification Callbacks Linked Successfully!");
    }

    @Override
    public void update(String message) {
        System.out.println("📨 Notification Received in Service: " + message);

        if (inAppCallback != null) {
            inAppCallback.accept("🔔 " + message);
        } else {
            System.err.println("❌ Error: In-App Callback is NULL");
        }

        if (emailCallback != null) {
            emailCallback.accept("📧 Email Alert: \n" + message + "\n----------------");
        }
    }
}