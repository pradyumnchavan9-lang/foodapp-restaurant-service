package com.food_app.restaurant_service.repository;

import com.food_app.restaurant_service.enums.MenuCategory;
import com.food_app.restaurant_service.model.MenuItem;
import com.food_app.restaurant_service.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findAllByRestaurantAndCategory(Restaurant restaurant, MenuCategory category);
    List<MenuItem> findAllByRestaurant(Restaurant restaurant);
    List<MenuItem> findByNameContainingIgnoreCase(String searchText);
}
