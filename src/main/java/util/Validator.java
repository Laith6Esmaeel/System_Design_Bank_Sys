//package util;
//
//import model.account.Account;
//import model.account.state.AccountState;
//
//public class Validator {
//
//    public static void validateAmount(double amount) {
//        if (amount <= 0) throw new IllegalArgumentException("Amount must be > 0");
//    }
//
//    public static void validateAccountActive(Account a) {
//        if (a == null) throw new IllegalArgumentException("Account not found");
//        if (a.getStatus() != AccountState.ACTIVE) {
//            throw new IllegalStateException("Account is not active: " + a.getStatus());
//        }
//    }
//}
