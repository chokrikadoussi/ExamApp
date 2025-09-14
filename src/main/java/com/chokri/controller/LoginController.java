package com.chokri.controller;

import com.chokri.model.user.User;
import com.chokri.model.user.UserRole;
import com.chokri.repository.JsonDataStore;

import java.util.Optional;

public class LoginController {

    private final JsonDataStore dataStore;

    public LoginController(JsonDataStore dataStore) {
        this.dataStore = dataStore;
    }

    public User authenticate(String userId, UserRole expectedRole) {
        Optional<User> userOpt = dataStore.getUserById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getRole() == expectedRole) {
                return user;
            } else {
                // Rôle incorrect
                return null;
            }
        }
        return null;
    }

    /**
     *
     * @param userId
     * @param fullName
     * @param role
     * @return
     */
    public boolean createUser(String userId, String fullName, UserRole role) {
        Optional<User> existingUser = dataStore.getUserById(userId);
        if (existingUser.isPresent()) {
            return false; // User already exists
        }
        User newUser = new User(userId, fullName, role);
        return dataStore.saveUser(newUser);
    }
}
