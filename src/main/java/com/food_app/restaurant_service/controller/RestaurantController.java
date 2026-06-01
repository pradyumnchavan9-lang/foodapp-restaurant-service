package com.food_app.restaurant_service.controller;


import com.food_app.restaurant_service.dto.RestaurantRequest;
import com.food_app.restaurant_service.dto.RestaurantResponse;
import com.food_app.restaurant_service.service.RestaurantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/restaurant")
public class RestaurantController {

    private final RestaurantService restaurantService;
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping()
    public ResponseEntity<RestaurantResponse> createRestaurant(@RequestBody RestaurantRequest restaurantRequest,
                                                               @RequestHeader("X-USER-EMAIL") String email) {
        return new ResponseEntity<>(restaurantService.createRestaurant(restaurantRequest, email), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id){
        return new ResponseEntity<>(restaurantService.getRestaurantById(id), HttpStatus.OK);
    }

    @GetMapping("/my")
    public ResponseEntity<List<RestaurantResponse>> getMyRestaurants(@RequestHeader("X-USER-EMAIL") String email){
        return new ResponseEntity<>(restaurantService.getMyRestaurants(email), HttpStatus.OK);
    }

    @PutMapping("/{id}/toggle-status")
    public ResponseEntity<RestaurantResponse> toggleStatus(@PathVariable Long id,@RequestHeader("X-USER-EMAIL") String email){
        return new ResponseEntity<>(restaurantService.toggleStatus(id, email), HttpStatus.OK);
    }

    @GetMapping("/all")
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants(){
        return new ResponseEntity<>(restaurantService.getAllRestaurants(), HttpStatus.OK);
    }

    @GetMapping()
    public ResponseEntity<List<RestaurantResponse>> getNearbyRestaurants(@RequestParam double lat, @RequestParam double lon, @RequestParam double radius) {
        return new ResponseEntity<>(restaurantService.getNearbyRestaurants(lat, lon, radius), HttpStatus.OK);
    }
}
