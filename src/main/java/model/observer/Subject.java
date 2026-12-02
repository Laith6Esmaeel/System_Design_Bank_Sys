//package model.observer;
//
//
//
//import java.util.ArrayList;
//import java.util.List;
//
//public abstract class Subject {
//    private List<Observer> observers = new ArrayList<>();
//
//    public void attach(Observer observer) {
//        observers.add(observer);
//    }
//
//    public void notifyObservers(String message) {
//        for (Observer observer : observers) {
//            observer.update(message);
//        }
//    }
//}

package model.observer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class Subject implements Serializable {
    private transient  List<Observer> observers = new ArrayList<>();

    public void attach(Observer observer) {
        if(observer != null) {
            observers = new ArrayList<>();
            observers.add(observer);
            System.out.println("✅ Observer Attached! Count: " + observers.size());
        }
    }

    public void notifyObservers(String message) {
        System.out.println("📣 Broadcasting Notification: " + message);

        if (observers.isEmpty()) {
            System.out.println("⚠️ Warning: No observers attached to this subject!");
        }

        for (Observer observer : observers) {
            observer.update(message);
        }
    }
}