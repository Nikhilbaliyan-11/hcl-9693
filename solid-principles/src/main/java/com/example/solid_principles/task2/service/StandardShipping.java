package com.example.solid_principles.task2.service;

import org.springframework.stereotype.Component;

@Component("standard")
public class StandardShipping implements ShippingStrategy {
    @Override
    public double calculate(double orderWeight) {
        return orderWeight * 1.5;
    }
}
