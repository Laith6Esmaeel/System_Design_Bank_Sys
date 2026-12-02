package repository;

import model.account.Account;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AccountRepository {
    private static AccountRepository instance; // Singleton
    private Map<String, Account> accountTable = new HashMap<>();

    private AccountRepository() {}

    public static synchronized AccountRepository getInstance() {
        if (instance == null) {
            instance = new AccountRepository();
        }
        return instance;
    }

    public void save(Account account) {
        accountTable.put(account.getAccountNumber(), account);
        System.out.println("Saved account " + account.getAccountNumber() + " to DB.");
    }

    public Optional<Account> findById(String id) {
        return Optional.ofNullable(accountTable.get(id));
    }

    public void update(Account account) {
        accountTable.put(account.getAccountNumber(), account);
    }

    public Map<String, Account> findAll() {
        return accountTable;
    }
}