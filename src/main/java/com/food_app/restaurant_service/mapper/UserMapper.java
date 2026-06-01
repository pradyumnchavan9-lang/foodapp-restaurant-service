package com.food_app.restaurant_service.mapper;


import com.food_app.restaurant_service.dto.OwnerResponse;
import com.food_app.restaurant_service.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public OwnerResponse userToOwnerResponse(User user) {
        OwnerResponse ownerResponse = new OwnerResponse();
        ownerResponse.setEmail(user.getEmail());
        return ownerResponse;
    }
}
