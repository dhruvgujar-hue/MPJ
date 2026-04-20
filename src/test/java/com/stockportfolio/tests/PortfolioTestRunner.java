package com.stockportfolio.tests;

import com.stockportfolio.model.Portfolio;
import com.stockportfolio.model.RiskLevel;
import com.stockportfolio.model.RiskReport;
import com.stockportfolio.model.Stock;
import com.stockportfolio.service.MarketDataService;
import com.stockportfolio.service.RiskAnalyzer;

public class PortfolioTestRunner {
    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;

        if (run("adds and merges the same stock symbol", PortfolioTestRunner::testAddAndMergeStock)) {
            passed++;
        } else {
            failed++;
        }

        if (run("calculates total value and profit/loss", PortfolioTestRunner::testPortfolioTotals)) {
            passed++;
        } else {
            failed++;
        }

        if (run("detects high risk for a concentrated portfolio", PortfolioTestRunner::testHighRiskAnalysis)) {
            passed++;
        } else {
            failed++;
        }

        System.out.println();
        System.out.println("Passed: " + passed + ", Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static boolean run(String name, Runnable test) {
        try {
            test.run();
            System.out.println("[PASS] " + name);
            return true;
        } catch (AssertionError error) {
            System.out.println("[FAIL] " + name + " -> " + error.getMessage());
            return false;
        }
    }

    private static void testAddAndMergeStock() {
        Portfolio portfolio = new Portfolio();
        portfolio.addStock(new Stock("AAPL", 10, 180.0, 215.25, "Technology"));
        portfolio.addStock(new Stock("AAPL", 5, 200.0, 215.25, "Technology"));

        assertTrue(portfolio.getStocks().size() == 1, "Expected a single merged stock entry.");
        Stock stock = portfolio.getStocks().get(0);
        assertTrue(stock.getQuantity() == 15, "Expected merged quantity of 15.");
        assertTrue(Math.abs(stock.getBuyPrice() - 186.6666666667) < 0.0001, "Expected weighted buy price.");
    }

    private static void testPortfolioTotals() {
        Portfolio portfolio = new Portfolio();
        portfolio.addStock(new Stock("MSFT", 2, 400.0, 425.80, "Technology"));
        portfolio.addStock(new Stock("KO", 10, 60.0, 63.40, "Consumer Staples"));

        assertTrue(Math.abs(portfolio.calculateTotalInvestment() - 1400.0) < 0.0001, "Unexpected total investment.");
        assertTrue(Math.abs(portfolio.calculateTotalValue() - 1485.6) < 0.0001, "Unexpected total value.");
        assertTrue(Math.abs(portfolio.calculateProfitLoss() - 85.6) < 0.0001, "Unexpected profit/loss.");
    }

    private static void testHighRiskAnalysis() {
        Portfolio portfolio = new Portfolio();
        portfolio.addStock(new Stock("TSLA", 20, 150.0, 248.90, "Automotive"));

        RiskAnalyzer analyzer = new RiskAnalyzer(new MarketDataService());
        RiskReport report = analyzer.calculateRisk(portfolio);

        assertTrue(report.getRiskLevel() == RiskLevel.HIGH, "Expected a high-risk result for one concentrated holding.");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}