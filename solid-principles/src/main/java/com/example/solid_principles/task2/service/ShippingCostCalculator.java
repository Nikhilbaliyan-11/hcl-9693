package com.example.solid_principles.task2.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ShippingCostCalculator {
    private final Map<String, ShippingStrategy> strategies;

    public ShippingCostCalculator(Map<String, ShippingStrategy> strategies) {
        this.strategies = strategies;
    }

    public double calculateCost(String shippingType, double weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight must be greater than zero");
        }
        ShippingStrategy strategy = strategies.get(shippingType.toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported shipping type: " + shippingType);
        }
        return strategy.calculate(weight);
    }
}