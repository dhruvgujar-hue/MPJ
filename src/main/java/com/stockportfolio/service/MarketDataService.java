package com.stockportfolio.service;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MarketDataService {
    private final Map<String, Double> currentPrices = new HashMap<>();
    private final Map<String, String> sectors = new HashMap<>();
    private final Map<String, Double> volatilityHints = new HashMap<>();

    public MarketDataService() {
        seedData();
    }

    private void seedData() {
        register("AAPL", 215.25, "Technology", 0.18);
        register("MSFT", 425.80, "Technology", 0.15);
        register("GOOGL", 172.40, "Technology", 0.20);
        register("AMZN", 189.60, "Consumer Discretionary", 0.22);
        register("TSLA", 248.90, "Automotive", 0.40);
        register("NVDA", 122.35, "Technology", 0.35);
        register("JPM", 198.10, "Financial", 0.16);
        register("V", 274.20, "Financial", 0.14);
        register("WMT", 72.85, "Consumer Staples", 0.10);
        register("KO", 63.40, "Consumer Staples", 0.08);
        register("PFE", 28.65, "Healthcare", 0.12);
    }

    private void register(String symbol, double price, String sector, double volatilityHint) {
        String normalized = normalize(symbol);
        currentPrices.put(normalized, price);
        sectors.put(normalized, sector);
        volatilityHints.put(normalized, volatilityHint);
    }

    public double getCurrentPrice(String symbol) {
        String normalized = normalize(symbol);
        return currentPrices.computeIfAbsent(normalized, this::generateFallbackPrice);
    }

    public String getSector(String symbol) {
        String normalized = normalize(symbol);
        return sectors.getOrDefault(normalized, "Miscellaneous");
    }

    public double getVolatilityHint(String symbol) {
        String normalized = normalize(symbol);
        return volatilityHints.getOrDefault(normalized, 0.18);
    }

    private double generateFallbackPrice(String symbol) {
        int hash = Math.abs(symbol.hashCode());
        return 25.0 + (hash % 450);
    }

    private String normalize(String symbol) {
        return symbol == null ? "" : symbol.trim().toUpperCase(Locale.ROOT);
    }
}