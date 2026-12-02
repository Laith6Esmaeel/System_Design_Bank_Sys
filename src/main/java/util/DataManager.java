package util;

import java.io.*;

public class DataManager {

    // حفظ كائن واحد (أو قائمة/خريطة كاملة) في ملف
    public static void save(Object data, String fileName) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(data);
            System.out.println("💾 Data saved to " + fileName);
        } catch (IOException e) {
            System.err.println("❌ Error saving data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // تحميل البيانات من ملف
    public static Object load(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) return null; // الملف غير موجود (أول تشغيل)

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            return ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("❌ Error loading data: " + e.getMessage());
            return null;
        }
    }
}
