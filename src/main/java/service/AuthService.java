//package service;
//
//import model.user.Role;
//import model.user.User;
//
//import java.util.HashMap;
//import java.util.Map;
//
//public class AuthService {
//    private Map<String, User> users = new HashMap<>();
//    private static AuthService instance; // Singleton
//
//    private AuthService() {
//        // --- بيانات تجريبية (Mock Data) ---
//        // اسم المستخدم / كلمة السر / الدور
//
//        // 1. حساب أدمن (يرى كل شيء)
//        users.put("admin", new User("admin", "123", Role.ADMIN));
//
//        // 2. حساب عميل (يرى تبويب العمليات فقط)
//        users.put("ali", new User("ali", "123", Role.CUSTOMER));
//
//        // 3. حساب مدير (يرى تبويب الموافقات والتقارير)
//        users.put("manager", new User("manager", "123", Role.MANAGER));
//    }
//    public boolean register(String username, String password, Role role) {
//        if (users.containsKey(username)) {
//            return false; // المستخدم موجود مسبقاً
//        }
//        users.put(username, new User(username, password, role));
//        return true; // تم التسجيل بنجاح
//    }
//    public static synchronized AuthService getInstance() {
//        if (instance == null) {
//            instance = new AuthService();
//        }
//        return instance;
//    }
//    public User login(String username, String password) {
//        User user = users.get(username);
//        if (user != null && user.validatePassword(password)) {
//            return user;
//        }
//        return null; // فشل الدخول
//    }
//}
package service;

import model.user.Role;
import model.user.User;
import util.DataManager;

import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private static AuthService instance;
    private Map<String, User> users;
    private final String FILE_NAME = "users.dat";

    @SuppressWarnings("unchecked")
    private AuthService() {
        // محاولة تحميل البيانات القديمة
        Object data = DataManager.load(FILE_NAME);
        if (data != null) {
            users = (Map<String, User>) data;
            System.out.println("✅ Users loaded from file.");
        } else {
            // بيانات أولية إذا لم يوجد ملف
            users = new HashMap<>();
            users.put("admin", new User("admin", "123", Role.ADMIN));
            users.put("ali", new User("ali", "123", Role.CUSTOMER));
            users.put("manager", new User("manager", "123", Role.MANAGER));
            save();
        }
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) instance = new AuthService();
        return instance;
    }

    public User login(String username, String password) {
        User user = users.get(username);
        if (user != null && user.validatePassword(password)) return user;
        return null;
    }

    public boolean register(String username, String password, Role role) {
        if (users.containsKey(username)) return false;
        users.put(username, new User(username, password, role));

        save();
        return true;
    }

    public void save() {
        DataManager.save(users, FILE_NAME);
    }
}
