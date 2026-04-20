package com.stockportfolio.service;

import com.stockportfolio.model.Portfolio;
import com.stockportfolio.model.Stock;
import com.stockportfolio.model.User;
import com.stockportfolio.storage.FileStorage;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class PortfolioService {
    private final Map<String, User> users = new LinkedHashMap<>();
    private final FileStorage fileStorage;
    private final MarketDataService marketDataService;

    public PortfolioService(FileStorage fileStorage, MarketDataService marketDataService) {
        this.fileStorage = fileStorage;
        this.marketDataService = marketDataService;
        reload();
    }

    public synchronized void reload() {
        users.clear();
        users.putAll(fileStorage.loadAll(marketDataService));
    }

    public synchronized User createUser(String fullName, String username, String password) {
        String normalized = normalize(username);
        if (users.containsKey(normalized)) {
            throw new IllegalArgumentException("User already exists.");
        }
        User user = new User(username.trim(), password, fullName.trim());
        users.put(normalized, user);
        save();
        return user;
    }

    public synchronized User login(String username, String password) {
        User user = users.get(normalize(username));
        if (user == null || !user.authenticate(password)) {
            return null;
        }
        return user;
    }

    public synchronized boolean addStock(String username, String symbol, int quantity, double buyPrice) {
        User user = requireUser(username);
        String normalizedSymbol = symbol.trim().toUpperCase(Locale.ROOT);
        double currentPrice = marketDataService.getCurrentPrice(normalizedSymbol);
        String sector = marketDataService.getSector(normalizedSymbol);
        user.getPortfolio().addStock(normalizedSymbol, quantity, buyPrice, currentPrice, sector);
        save();
        return true;
    }

    // Overloaded service method for callers that already built a Stock object.
    public synchronized boolean addStock(String username, Stock stock) {
        User user = requireUser(username);
        Stock normalizedStock = new Stock(
                stock.getSymbol().trim().toUpperCase(Locale.ROOT),
                stock.getQuantity(),
                stock.getBuyPrice(),
                marketDataService.getCurrentPrice(stock.getSymbol()),
                marketDataService.getSector(stock.getSymbol())
        );
        user.getPortfolio().addStock(normalizedStock);
        save();
        return true;
    }

    public synchronized boolean removeStock(String username, String symbol) {
        User user = requireUser(username);
        boolean removed = user.getPortfolio().removeStock(symbol);
        if (removed) {
            save();
        }
        return removed;
    }

    public synchronized void refreshPortfolioPrices(User user) {
        Portfolio portfolio = user.getPortfolio();
        for (Stock stock : portfolio.getStocks()) {
            stock.updateCurrentPrice(marketDataService.getCurrentPrice(stock.getSymbol()));
            stock.setSector(marketDataService.getSector(stock.getSymbol()));
        }
    }

    public synchronized Collection<User> getAllUsers() {
        return users.values();
    }

    public synchronized User getUser(String username) {
        return users.get(normalize(username));
    }

    public synchronized void save() {
        fileStorage.saveUsers(users.values());
        fileStorage.saveStocks(users.values());
    }

    private User requireUser(String username) {
        User user = getUser(username);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }
        return user;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}