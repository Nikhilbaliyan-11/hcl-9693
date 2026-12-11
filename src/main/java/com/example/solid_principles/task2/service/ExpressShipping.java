package com.example.solid_principles.task2.service;

import org.springframework.stereotype.Component;

@Component("express")
public class ExpressShipping implements ShippingStrategy {
    @Override
    public double calculate(double orderWeight) {
        return orderWeight * 3.0 + 10.0;
    }
}