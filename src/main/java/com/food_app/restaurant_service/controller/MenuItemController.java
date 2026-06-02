package com.food_app.restaurant_service.controller;

import com.food_app.restaurant_service.dto.MenuItemRequest;
import com.food_app.restaurant_service.dto.MenuItemResponse;
import com.food_app.restaurant_service.enums.MenuCategory;
import com.food_app.restaurant_service.service.MenuItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/restaurant/{restaurantId}/menu")
public class MenuItemController {

    private final MenuItemService menuItemService;
    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @PostMapping()
    public ResponseEntity<MenuItemResponse> createMenuItem(@RequestBody MenuItemRequest menuItemRequest, @PathVariable Long restaurantId,
                                                           @RequestHeader("X-USER-EMAIL") String email){
        return new ResponseEntity<>(menuItemService.createMenuItem(menuItemRequest, restaurantId, email), HttpStatus.CREATED);
    }


    @DeleteMapping("/{menuItemId}")
    public ResponseEntity<?> deleteMenuItem(@PathVariable Long menuItemId,
                                            @RequestHeader("X-USER-EMAIL") String email){
        menuItemService.deleteMenuItem(menuItemId, email);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{menuItemId}/available")
    public ResponseEntity<MenuItemResponse> updateMenuItem(@PathVariable Long menuItemId,
                                                           @RequestHeader("X-USER-EMAIL") String email){
        return new ResponseEntity<>(menuItemService.updateAvailability(menuItemId, email), HttpStatus.OK);
    }

    @GetMapping()
    public ResponseEntity<List<MenuItemResponse>> getAllByRestaurantAndCategory(@PathVariable Long restaurantId, @RequestParam(required = false) MenuCategory category){
        if(category == null) {
            return new ResponseEntity<>(menuItemService.getMenuByRestaurant(restaurantId), HttpStatus.OK);
        }
        return new ResponseEntity<>(menuItemService.getAllByRestaurantAndCategory(restaurantId, category), HttpStatus.OK);
    }

}
