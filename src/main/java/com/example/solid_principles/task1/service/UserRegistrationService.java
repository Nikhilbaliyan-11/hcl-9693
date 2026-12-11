package com.example.solid_principles.task1.service;

import com.example.solid_principles.task1.model.User;
import com.example.solid_principles.task1.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserRegistrationService {
    private final UserValidator validator;
    private final UserRepository repository;
    private final EmailService emailService;

    public UserRegistrationService(
            UserValidator validator,
            UserRepository repository,
            EmailService emailService) {
        this.validator = validator;
        this.repository = repository;
        this.emailService = emailService;
    }

    public void register(User user) {
        validator.validate(user);
        repository.save(user);
        emailService.sendWelcomeEmail(user.email());
    }
}
