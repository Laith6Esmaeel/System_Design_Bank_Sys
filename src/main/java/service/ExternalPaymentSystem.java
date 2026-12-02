package service;

public class ExternalPaymentSystem {
    public void makePayment(String userID, double amt) {
        System.out.println("External System Processing payment: " + amt + " for user " + userID);
    }
}
