package com.example.solid_principles.task1.repository;

import com.example.solid_principles.task1.model.User;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class UserRepository {
    private final List<User> users = new ArrayList<>();

    public void save(User user) {
        users.add(user);
        System.out.println("Saved user to database: " + user.email());
    }

    public List<User> findAll() {
        return List.copyOf(users);
    }
}