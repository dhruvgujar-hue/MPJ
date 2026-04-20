package com.stockportfolio.storage;

import com.stockportfolio.model.Stock;
import com.stockportfolio.model.User;
import com.stockportfolio.service.MarketDataService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class FileStorage {
    private final Path dataDirectory = Paths.get("data");
    private final Path usersFile = dataDirectory.resolve("users.txt");
    private final Path stocksFile = dataDirectory.resolve("stocks.txt");

    public Map<String, User> loadAll(MarketDataService marketDataService) {
        ensureDataDirectory();
        seedSampleDataIfEmpty();
        Map<String, User> users = loadUsers();
        loadStocks(users, marketDataService);
        return users;
    }

    public Map<String, User> loadUsers() {
        Map<String, User> users = new LinkedHashMap<>();
        if (!Files.exists(usersFile)) {
            return users;
        }

        try {
            List<String> lines = Files.readAllLines(usersFile, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line == null || line.isBlank()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 3) {
                    continue;
                }
                String username = parts[0].trim();
                String password = parts[1].trim();
                String fullName = parts[2].trim();
                users.put(username.toLowerCase(Locale.ROOT), new User(username, password, fullName));
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load users", exception);
        }

        return users;
    }

    public void loadStocks(Map<String, User> users, MarketDataService marketDataService) {
        if (!Files.exists(stocksFile)) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(stocksFile, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line == null || line.isBlank()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 4) {
                    continue;
                }

                String username = parts[0].trim().toLowerCase(Locale.ROOT);
                User user = users.get(username);
                if (user == null) {
                    continue;
                }

                String symbol = parts[1].trim();
                int quantity = Integer.parseInt(parts[2].trim());
                double buyPrice = Double.parseDouble(parts[3].trim());
                double currentPrice = marketDataService.getCurrentPrice(symbol);
                String sector = marketDataService.getSector(symbol);
                user.getPortfolio().addStock(new Stock(symbol, quantity, buyPrice, currentPrice, sector));
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load stocks", exception);
        }
    }

    public void saveUsers(Collection<User> users) {
        ensureDataDirectory();
        StringBuilder builder = new StringBuilder();
        for (User user : users) {
            builder.append(user.getUsername()).append('|')
                    .append(user.getPassword()).append('|')
                    .append(user.getFullName() == null ? "" : user.getFullName())
                    .append(System.lineSeparator());
        }
        writeFile(usersFile, builder.toString());
    }

    public void saveStocks(Collection<User> users) {
        ensureDataDirectory();
        StringBuilder builder = new StringBuilder();
        for (User user : users) {
            for (Stock stock : user.getPortfolio().getStocks()) {
                builder.append(user.getUsername()).append('|')
                        .append(stock.getSymbol()).append('|')
                        .append(stock.getQuantity()).append('|')
                        .append(stock.getBuyPrice())
                        .append(System.lineSeparator());
            }
        }
        writeFile(stocksFile, builder.toString());
    }

    private void writeFile(Path file, String content) {
        try {
            Files.writeString(file, content, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to write file: " + file, exception);
        }
    }

    private void ensureDataDirectory() {
        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create data directory", exception);
        }
    }

    private void seedSampleDataIfEmpty() {
        try {
            ensureUserRecord("demo|demo123|Demo Investor");
            ensureUserRecord("john|1234|John Carter");

            ensureStockRecord("demo|AAPL|12|182.50");
            ensureStockRecord("demo|MSFT|4|398.00");
            ensureStockRecord("demo|KO|20|58.20");
            ensureStockRecord("john|TSLA|3|230.00");
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to seed sample data", exception);
        }
    }

    private void ensureUserRecord(String line) throws IOException {
        if (!Files.exists(usersFile)) {
            Files.writeString(usersFile, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return;
        }

        List<String> lines = Files.readAllLines(usersFile, StandardCharsets.UTF_8);
        Set<String> usernames = new HashSet<>();
        for (String existing : lines) {
            if (existing == null || existing.isBlank()) {
                continue;
            }
            String[] parts = existing.split("\\|", -1);
            if (parts.length >= 1) {
                usernames.add(parts[0].trim().toLowerCase(Locale.ROOT));
            }
        }

        String candidateUsername = line.split("\\|", -1)[0].trim().toLowerCase(Locale.ROOT);
        if (!usernames.contains(candidateUsername)) {
            Files.writeString(usersFile, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.APPEND);
        }
    }

    private void ensureStockRecord(String line) throws IOException {
        if (!Files.exists(stocksFile)) {
            Files.writeString(stocksFile, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return;
        }

        List<String> lines = Files.readAllLines(stocksFile, StandardCharsets.UTF_8);
        Set<String> normalizedExisting = new HashSet<>();
        for (String existing : lines) {
            String normalized = normalizeStockLine(existing);
            if (normalized != null) {
                normalizedExisting.add(normalized);
            }
        }

        String candidate = normalizeStockLine(line);
        if (candidate != null && !normalizedExisting.contains(candidate)) {
            Files.writeString(stocksFile, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.APPEND);
        }
    }

    private String normalizeStockLine(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length < 4) {
            return null;
        }

        try {
            String username = parts[0].trim().toLowerCase(Locale.ROOT);
            String symbol = parts[1].trim().toUpperCase(Locale.ROOT);
            int quantity = Integer.parseInt(parts[2].trim());
            double buyPrice = Double.parseDouble(parts[3].trim());
            return username + "|" + symbol;
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}