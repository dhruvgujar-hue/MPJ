package com.stockportfolio.service;

import com.stockportfolio.model.Portfolio;
import com.stockportfolio.model.RiskLevel;
import com.stockportfolio.model.RiskReport;
import com.stockportfolio.model.Stock;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class RiskAnalyzer implements RiskCalculable {
    private final MarketDataService marketDataService;

    public RiskAnalyzer(MarketDataService marketDataService) {
        this.marketDataService = marketDataService;
    }

    @Override
    public RiskReport calculateRisk(Portfolio portfolio) {
        List<Stock> stocks = portfolio.getStocks();
        if (stocks.isEmpty()) {
            return new RiskReport(RiskLevel.LOW, 100.0, 0.0, "No holdings. Risk is low because the portfolio is empty.");
        }

        double totalValue = portfolio.calculateTotalValue();
        double volatilitySum = 0.0;
        double maxPositionRatio = 0.0;

        for (Stock stock : stocks) {
            double currentPrice = marketDataService.getCurrentPrice(stock.getSymbol());
            double stockValue = currentPrice * stock.getQuantity();
            double positionRatio = totalValue == 0.0 ? 0.0 : stockValue / totalValue;
            maxPositionRatio = Math.max(maxPositionRatio, positionRatio);

            double priceDeviation = Math.abs(currentPrice - stock.getBuyPrice()) / Math.max(1.0, stock.getBuyPrice());
            double marketHint = marketDataService.getVolatilityHint(stock.getSymbol());
            volatilitySum += (priceDeviation * 0.7) + (marketHint * 0.3);
        }

        double averageVolatility = volatilitySum / stocks.size();
        Set<String> sectors = portfolio.getDistinctSectors();
        double diversificationScore = Math.min(100.0, (sectors.size() * 25.0) + ((1.0 - maxPositionRatio) * 50.0));
        RiskLevel riskLevel = determineRiskLevel(stocks.size(), sectors.size(), maxPositionRatio, averageVolatility);

        String summary = buildSummary(stocks.size(), sectors.size(), maxPositionRatio, averageVolatility, riskLevel);
        return new RiskReport(riskLevel, diversificationScore, averageVolatility * 100.0, summary);
    }

    private RiskLevel determineRiskLevel(int positionCount, int sectorCount, double maxPositionRatio, double averageVolatility) {
        if (positionCount == 0) {
            return RiskLevel.LOW;
        }
        if (positionCount == 1 || sectorCount <= 1 || maxPositionRatio >= 0.55 || averageVolatility >= 0.25) {
            return RiskLevel.HIGH;
        }
        if (sectorCount == 2 || maxPositionRatio >= 0.35 || averageVolatility >= 0.12) {
            return RiskLevel.MEDIUM;
        }
        return RiskLevel.LOW;
    }

    private String buildSummary(int positionCount, int sectorCount, double maxPositionRatio, double averageVolatility, RiskLevel riskLevel) {
        return String.format(Locale.ROOT,
                "Holdings: %d, sectors: %d, largest position: %.2f%%, average volatility: %.2f%%, risk level: %s",
                positionCount,
                sectorCount,
                maxPositionRatio * 100.0,
                averageVolatility * 100.0,
                riskLevel);
    }
}