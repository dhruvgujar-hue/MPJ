package com.stockportfolio.main;

import com.stockportfolio.model.Portfolio;
import com.stockportfolio.model.RiskReport;
import com.stockportfolio.model.Stock;
import com.stockportfolio.model.User;
import com.stockportfolio.service.MarketDataService;
import com.stockportfolio.service.PortfolioService;
import com.stockportfolio.service.RiskAnalyzer;
import com.stockportfolio.service.RiskCalculable;
import com.stockportfolio.storage.FileStorage;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private final Scanner scanner = new Scanner(System.in);
    private final MarketDataService marketDataService = new MarketDataService();
    private final PortfolioService portfolioService = new PortfolioService(new FileStorage(), marketDataService);
    private final RiskCalculable riskAnalyzer = new RiskAnalyzer(marketDataService);

    public static void main(String[] args) {
        new Main().start();
    }

    private void start() {
        System.out.println("Stock Market Portfolio & Risk Analysis System");
        System.out.println("==============================================");

        boolean running = true;
        while (running) {
            try {
                System.out.println();
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Choose an option: ");
                int choice = readInt();

                switch (choice) {
                    case 1 -> registerUser();
                    case 2 -> loginUser();
                    case 3 -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid number.");
            }
        }

        portfolioService.save();
        System.out.println("Goodbye.");
    }

    private void registerUser() {
        System.out.print("Full name: ");
        String fullName = readText();
        System.out.print("Username: ");
        String username = readText();
        System.out.print("Password: ");
        String password = readText();

        try {
            portfolioService.createUser(fullName, username, password);
            System.out.println("User created successfully.");
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }

    private void loginUser() {
        System.out.print("Username: ");
        String username = readText();
        System.out.print("Password: ");
        String password = readText();

        User user = portfolioService.login(username, password);
        if (user == null) {
            System.out.println("Invalid username or password.");
            return;
        }

        System.out.println("Welcome, " + user.getFullName() + ".");
        userMenu(user);
    }

    private void userMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            try {
                System.out.println();
                System.out.println("1. View Portfolio");
                System.out.println("2. Add Stock");
                System.out.println("3. Remove Stock");
                System.out.println("4. Analyze Portfolio Value");
                System.out.println("5. Analyze Risk");
                System.out.println("6. Logout");
                System.out.print("Choose an option: ");
                int choice = readInt();

                switch (choice) {
                    case 1 -> viewPortfolio(user);
                    case 2 -> addStock(user);
                    case 3 -> removeStock(user);
                    case 4 -> analyzeValue(user);
                    case 5 -> analyzeRisk(user);
                    case 6 -> loggedIn = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private void viewPortfolio(User user) {
        portfolioService.refreshPortfolioPrices(user);
        Portfolio portfolio = user.getPortfolio();
        List<Stock> stocks = portfolio.getStocks();

        if (stocks.isEmpty()) {
            System.out.println("Portfolio is empty.");
            return;
        }

        System.out.println();
        System.out.printf("%-10s %-10s %-12s %-12s %-12s %-12s %-20s%n",
                "Symbol", "Qty", "Buy Price", "Current", "Value", "P/L", "Sector");
        for (Stock stock : stocks) {
            System.out.printf(Locale.ROOT, "%-10s %-10d %-12.2f %-12.2f %-12.2f %-12.2f %-20s%n",
                    stock.getSymbol(),
                    stock.getQuantity(),
                    stock.getBuyPrice(),
                    stock.getCurrentPrice(),
                    stock.calculateValue(),
                    stock.calculateProfitLoss(),
                    stock.getSector());
        }

        System.out.printf(Locale.ROOT, "%nTotal Investment: %.2f%n", portfolio.calculateTotalInvestment());
        System.out.printf(Locale.ROOT, "Total Current Value: %.2f%n", portfolio.calculateTotalValue());
        System.out.printf(Locale.ROOT, "Profit / Loss: %.2f%n", portfolio.calculateProfitLoss());
    }

    private void addStock(User user) {
        System.out.print("Stock symbol: ");
        String symbol = readText();
        System.out.print("Quantity: ");
        int quantity = readPositiveInt();
        System.out.print("Buy price: ");
        double buyPrice = readPositiveDouble();

        try {
            portfolioService.addStock(user.getUsername(), symbol, quantity, buyPrice);
            System.out.println("Stock added successfully.");
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }

    private void removeStock(User user) {
        System.out.print("Stock symbol to remove: ");
        String symbol = readText();
        boolean removed = portfolioService.removeStock(user.getUsername(), symbol);
        if (removed) {
            System.out.println("Stock removed successfully.");
        } else {
            System.out.println("Stock not found.");
        }
    }

    private void analyzeValue(User user) {
        portfolioService.refreshPortfolioPrices(user);
        Portfolio portfolio = user.getPortfolio();
        System.out.printf(Locale.ROOT, "Total Investment: %.2f%n", portfolio.calculateTotalInvestment());
        System.out.printf(Locale.ROOT, "Total Current Value: %.2f%n", portfolio.calculateTotalValue());
        System.out.printf(Locale.ROOT, "Profit / Loss: %.2f%n", portfolio.calculateProfitLoss());
    }

    private void analyzeRisk(User user) {
        portfolioService.refreshPortfolioPrices(user);
        RiskReport report = riskAnalyzer.calculateRisk(user.getPortfolio());
        System.out.println();
        System.out.println(report);
    }

    private int readInt() {
        int value = Integer.parseInt(readText());
        return value;
    }

    private int readPositiveInt() {
        int value = Integer.parseInt(readText());
        if (value <= 0) {
            throw new IllegalArgumentException("Value must be greater than zero.");
        }
        return value;
    }

    private double readPositiveDouble() {
        double value = Double.parseDouble(readText());
        if (value <= 0.0) {
            throw new IllegalArgumentException("Value must be greater than zero.");
        }
        return value;
    }

    private String readText() {
        return scanner.nextLine().trim();
    }
}