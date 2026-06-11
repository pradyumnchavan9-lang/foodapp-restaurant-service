package com.food_app.restaurant_service.service;

import com.food_app.restaurant_service.model.User;
import com.food_app.restaurant_service.model.UserRegisteredEvent;
import com.food_app.restaurant_service.repository.UserRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class UserEventConsumerService {

    private final UserRepository userRepository;

    public UserEventConsumerService(UserRepository userRepository) {
        this.userRepository = userRepository;
        System.out.println("UserEventConsumerService CREATED");
    }

    @KafkaListener(topics = "user-registered", groupId = "restaurant-service-group")
    public void consume(UserRegisteredEvent event){
        System.out.println("EVENT RECEIVED = " + event);
        if(!userRepository.existsByEmail(event.getEmail())) {
            System.out.println("EVENT RECEIVED = " + event);
            User user = new User();
            user.setEmail(event.getEmail());
            user.setRole(event.getRole());
            userRepository.save(user);
        }
    }

}
