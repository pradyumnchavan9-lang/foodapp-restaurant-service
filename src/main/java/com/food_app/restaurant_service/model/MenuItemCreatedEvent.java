package com.food_app.restaurant_service.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MenuItemCreatedEvent {

    private Long id;
    private String name;
    private Double price;
    private Long restaurantId;

}
