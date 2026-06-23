package com.food_app.restaurant_service.service;


import com.food_app.restaurant_service.dto.RestaurantRequest;
import com.food_app.restaurant_service.dto.RestaurantResponse;
import com.food_app.restaurant_service.enums.Role;
import com.food_app.restaurant_service.exception.RestaurantNotFoundException;
import com.food_app.restaurant_service.exception.UnauthorizedException;
import com.food_app.restaurant_service.mapper.AddressMapper;
import com.food_app.restaurant_service.mapper.RestaurantMapper;
import com.food_app.restaurant_service.mapper.UserMapper;
import com.food_app.restaurant_service.model.Address;
import com.food_app.restaurant_service.model.Restaurant;
import com.food_app.restaurant_service.model.RestaurantCreatedEvent;
import com.food_app.restaurant_service.model.User;
import com.food_app.restaurant_service.repository.AddressRepository;
import com.food_app.restaurant_service.repository.RestaurantRepository;
import com.food_app.restaurant_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RestaurantService {

    private final AuthService authService;
    private final RestaurantRepository restaurantRepository;
    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;
    private final RestaurantMapper restaurantMapper;
    private final KafkaTemplate<String, RestaurantCreatedEvent> kafkaTemplate;
    private final UserRepository userRepository;

    public RestaurantService(AuthService authService, RestaurantRepository restaurantRepository,
                             AddressRepository addressRepository, AddressMapper addressMapper,
                             RestaurantMapper restaurantMapper, UserRepository userRepository,
                             KafkaTemplate<String, RestaurantCreatedEvent> kafkaTemplate) {
        this.authService = authService;
        this.restaurantRepository = restaurantRepository;
        this.addressRepository = addressRepository;
        this.addressMapper = addressMapper;
        this.restaurantMapper = restaurantMapper;
        this.userRepository = userRepository;
        this.kafkaTemplate = kafkaTemplate;

    }

    //build Restaurant Response


    //create a restaurant
    @Transactional
    public RestaurantResponse createRestaurant(RestaurantRequest restaurantRequest, String email) {
        Restaurant restaurant = restaurantMapper.restaurantRequestToRestaurant(restaurantRequest);

        Address address = addressMapper.restaurantRequestToAddress(restaurantRequest);
        addressRepository.save(address);
        restaurant.setAddress(address);

        User user = authService.getLoggedInUser(email);
        restaurant.setUser(user);
        restaurantRepository.save(restaurant);

        //Publish to Kafka
        RestaurantCreatedEvent restaurantCreatedEvent = new RestaurantCreatedEvent();
        restaurantCreatedEvent.setId(restaurant.getId());
        restaurantCreatedEvent.setName(restaurant.getName());
        kafkaTemplate.send("restaurant-created",  restaurantCreatedEvent);

        return restaurantMapper.restaurantToRestaurantResponse(restaurant, user, address);
    }

    //get restaurant by id
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found"));
        return restaurantMapper.restaurantToRestaurantResponse(restaurant,restaurant.getUser(), restaurant.getAddress());
    }

    //Convert Restaurants to RestaurantsResponses
    public List<RestaurantResponse> convertRestaurants(List<Restaurant> restaurants) {
        List<RestaurantResponse> myRestaurantsResponses = new ArrayList<>();
        for (Restaurant restaurant : restaurants) {
            RestaurantResponse restaurantResponse = restaurantMapper.restaurantToRestaurantResponse(restaurant,restaurant.getUser(), restaurant.getAddress());
            myRestaurantsResponses.add(restaurantResponse);
        }
        return myRestaurantsResponses;
    }

    //Get restaurants of a user
    public List<RestaurantResponse> getMyRestaurants(String email) {
        User user = authService.getLoggedInUser(email);
        List<Restaurant> myRestaurants = restaurantRepository.findAllByUser(user);
        return convertRestaurants(myRestaurants);
    }

    //toggle restaurant status
    public RestaurantResponse toggleStatus(Long id, String email){
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found"));

        User user = authService.getLoggedInUser(email);
        if (user.getRole().equals(Role.RESTAURANT_OWNER) && user.equals(restaurant.getUser())) {
            restaurant.setIsOpen(!restaurant.getIsOpen());
            restaurantRepository.save(restaurant);
        }else{
            throw new UnauthorizedException("You are not the owner of this restaurant");
        }

        return restaurantMapper.restaurantToRestaurantResponse(restaurant, restaurant.getUser(), restaurant.getAddress());
    }

    //get all restaurants
    public List<RestaurantResponse> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findAll();
        return convertRestaurants(restaurants);
    }

    //find nearby restaurants
    public List<RestaurantResponse> getNearbyRestaurants(double lat, double lon, double radius) {
        return convertRestaurants(restaurantRepository.findNearbyRestaurants(lat, lon, radius));
    }
}
