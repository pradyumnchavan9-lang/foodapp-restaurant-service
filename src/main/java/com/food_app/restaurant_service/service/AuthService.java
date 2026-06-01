package com.food_app.restaurant_service.service;

import com.food_app.restaurant_service.exception.UserNotFoundException;
import com.food_app.restaurant_service.model.User;
import com.food_app.restaurant_service.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getLoggedInUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(() ->
                new UserNotFoundException("User with email " + email + " not found"));
    }
}
