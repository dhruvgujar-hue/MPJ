package com.stockportfolio.service;

import com.stockportfolio.model.Portfolio;
import com.stockportfolio.model.RiskReport;

public interface RiskCalculable {
    RiskReport calculateRisk(Portfolio portfolio);
}