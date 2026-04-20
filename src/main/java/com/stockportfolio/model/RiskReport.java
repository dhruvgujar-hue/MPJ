package com.stockportfolio.model;

public class RiskReport {
    private final RiskLevel riskLevel;
    private final double diversificationScore;
    private final double volatilityScore;
    private final String summary;

    public RiskReport(RiskLevel riskLevel, double diversificationScore, double volatilityScore, String summary) {
        this.riskLevel = riskLevel;
        this.diversificationScore = diversificationScore;
        this.volatilityScore = volatilityScore;
        this.summary = summary;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public double getDiversificationScore() {
        return diversificationScore;
    }

    public double getVolatilityScore() {
        return volatilityScore;
    }

    public String getSummary() {
        return summary;
    }

    @Override
    public String toString() {
        return "Risk Level: " + riskLevel + System.lineSeparator()
                + "Diversification Score: " + String.format("%.2f", diversificationScore) + System.lineSeparator()
                + "Volatility Score: " + String.format("%.2f", volatilityScore) + System.lineSeparator()
                + "Summary: " + summary;
    }
}