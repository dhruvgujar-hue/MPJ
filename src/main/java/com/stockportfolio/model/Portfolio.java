package com.stockportfolio.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public class Portfolio {
    private final List<Stock> stocks = new ArrayList<>();

    public synchronized void addStock(Stock stock) {
        String symbol = stock.getSymbol().toUpperCase(Locale.ROOT);
        Optional<Stock> existingStock = findStock(symbol);
        if (existingStock.isPresent()) {
            Stock existing = existingStock.get();
            int totalQuantity = existing.getQuantity() + stock.getQuantity();
            double weightedBuyPrice = ((existing.getBuyPrice() * existing.getQuantity())
                    + (stock.getBuyPrice() * stock.getQuantity())) / totalQuantity;
            existing.setQuantity(totalQuantity);
            existing.setBuyPrice(weightedBuyPrice);
            existing.updateCurrentPrice(stock.getCurrentPrice());
            if (stock.getSector() != null && !stock.getSector().isBlank()) {
                existing.setSector(stock.getSector());
            }
            return;
        }
        stocks.add(stock);
    }

    // Overloaded variant for callers that already have split stock fields.
    public synchronized void addStock(String symbol, int quantity, double buyPrice, double currentPrice, String sector) {
        addStock(new Stock(symbol, quantity, buyPrice, currentPrice, sector));
    }

    // Overloaded convenience variant with default sector.
    public synchronized void addStock(String symbol, int quantity, double buyPrice, double currentPrice) {
        addStock(symbol, quantity, buyPrice, currentPrice, "Miscellaneous");
    }

    public synchronized boolean removeStock(String symbol) {
        String normalized = symbol.toUpperCase(Locale.ROOT);
        return stocks.removeIf(stock -> stock.getSymbol().equalsIgnoreCase(normalized));
    }

    public synchronized boolean removeStock(Stock stock) {
        if (stock == null) {
            return false;
        }
        return removeStock(stock.getSymbol());
    }

    public synchronized Optional<Stock> findStock(String symbol) {
        return stocks.stream()
                .filter(stock -> stock.getSymbol().equalsIgnoreCase(symbol))
                .findFirst();
    }

    public synchronized List<Stock> getStocks() {
        return Collections.unmodifiableList(new ArrayList<>(stocks));
    }

    public synchronized double calculateTotalValue() {
        double total = 0.0;
        for (Stock stock : stocks) {
            Asset asset = stock;
            total += asset.calculateValue();
        }
        return total;
    }

    public synchronized double calculateTotalInvestment() {
        double total = 0.0;
        for (Stock stock : stocks) {
            total += stock.calculateInvestment();
        }
        return total;
    }

    public synchronized double calculateProfitLoss() {
        return calculateTotalValue() - calculateTotalInvestment();
    }

    public synchronized Set<String> getDistinctSectors() {
        Set<String> sectors = new HashSet<>();
        for (Stock stock : stocks) {
            if (stock.getSector() != null && !stock.getSector().isBlank()) {
                sectors.add(stock.getSector());
            }
        }
        return sectors;
    }

    public synchronized boolean isEmpty() {
        return stocks.isEmpty();
    }
}