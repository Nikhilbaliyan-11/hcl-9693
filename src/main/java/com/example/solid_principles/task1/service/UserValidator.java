package com.example.solid_principles.task1.service;

import com.example.solid_principles.task1.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserValidator {
    public void validate(User user) {
        if (user.email() == null || !user.email().contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }
        if (user.password() == null || user.password().length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
    }
}