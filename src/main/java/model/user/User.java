package model.user;

import util.CryptoUtil;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class User implements Serializable {
    private String username;
    private String password;
    private Role role;
    private String linkedAccountId;
    private List<String> myNotifications = new ArrayList<>();

    public User(String username, String password, Role role) {
        this.username = username;
        this.password = CryptoUtil.hash(password);
        this.role = role;
    }

    public boolean validatePassword(String inputPass) {
        String inputHash = CryptoUtil.hash(inputPass);

        return this.password.equals(inputHash);
    }

    public String getUsername() { return username; }
    public Role getRole() { return role; }
    public String getLinkedAccountId() { return linkedAccountId; }
    public void setLinkedAccountId(String linkedAccountId) { this.linkedAccountId = linkedAccountId; }

    public List<String> getMyNotifications() { return myNotifications; }
    public void addNotification(String msg) { this.myNotifications.add(msg); }
}
