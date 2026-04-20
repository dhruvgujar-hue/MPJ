package com.stockportfolio.model;

public class Stock extends Asset {
    private final String symbol;
    private int quantity;
    private double buyPrice;
    private String sector;

    public Stock(String symbol, int quantity, double buyPrice, double currentPrice, String sector) {
        super(symbol, currentPrice);
        this.symbol = symbol.toUpperCase();
        this.quantity = quantity;
        this.buyPrice = buyPrice;
        this.sector = sector;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getBuyPrice() {
        return buyPrice;
    }

    public void setBuyPrice(double buyPrice) {
        this.buyPrice = buyPrice;
    }

    public double getCurrentPrice() {
        return getPrice();
    }

    public void updateCurrentPrice(double currentPrice) {
        setPrice(currentPrice);
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    @Override
    public double calculateValue() {
        return getCurrentPrice() * quantity;
    }

    public double calculateInvestment() {
        return buyPrice * quantity;
    }

    public double calculateProfitLoss() {
        return calculateValue() - calculateInvestment();
    }

    @Override
    public String toString() {
        return "Stock{"
                + "symbol='" + symbol + '\''
                + ", quantity=" + quantity
                + ", buyPrice=" + buyPrice
                + ", currentPrice=" + getCurrentPrice()
                + ", sector='" + sector + '\''
                + '}';
    }
}