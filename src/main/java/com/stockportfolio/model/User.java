package com.stockportfolio.model;

public class User {
    private final String username;
    private String password;
    private String fullName;
    private final Portfolio portfolio;

    public User(String username, String password, String fullName) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.portfolio = new Portfolio();
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public boolean authenticate(String password) {
        return this.password.equals(password);
    }
}