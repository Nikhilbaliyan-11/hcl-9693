package com.example.solid_principles.task2.controller;

import com.example.solid_principles.task2.service.ShippingCostCalculator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
@RestController
@RequestMapping("/api/shipping")
public class ShippingController {
    private final ShippingCostCalculator calculator;

    public ShippingController(ShippingCostCalculator calculator) {
        this.calculator = calculator;
    }

    @GetMapping("/calculate")
    public ResponseEntity<?> calculate(
            @RequestParam String type,
            @RequestParam double weight) {
        try {
            double cost = calculator.calculateCost(type, weight);
            return ResponseEntity.ok(Map.of(
                    "shippingType", type,
                    "weight", weight,
                    "cost", cost
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}