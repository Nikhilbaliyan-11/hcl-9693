package com.example.solid_principles.task2.service;

import org.springframework.stereotype.Component;

@Component("overnight")
public class OvernightShipping implements ShippingStrategy {
    @Override
    public double calculate(double orderWeight) {
        return orderWeight * 5.0 + 25.0;
    }
}