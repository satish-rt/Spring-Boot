package com.example.demo.services;

import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entities.Driver;
import com.example.demo.entities.Restaurant;
import com.example.demo.repositories.DriverRepository;
import com.example.demo.repositories.RestaurantRepository;

@Service
public class PartnerAccountService {

    private final DriverRepository driverRepository;
    private final RestaurantRepository restaurantRepository;
    private final PasswordEncoder passwordEncoder;

    public PartnerAccountService(DriverRepository driverRepository,
            RestaurantRepository restaurantRepository, PasswordEncoder passwordEncoder) {
        this.driverRepository = driverRepository;
        this.restaurantRepository = restaurantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Restaurant> getRestaurants() {
        return (List<Restaurant>) restaurantRepository.findAll();
    }

    public List<Driver> getDrivers() {
        return driverRepository.findAll();
    }

    public Restaurant findRestaurant(String email) {
        return restaurantRepository.findByEmail(email);
    }

    public Driver findDriver(String email) {
        return driverRepository.findByEmail(email).orElse(null);
    }

    public Driver saveDriver(Driver driver) {
        return driverRepository.save(driver);
    }

    public Restaurant getRestaurant(long id) {
        return restaurantRepository.findById(id).orElse(null);
    }

    @Transactional
    public void assignRestaurantCredentials(long id, String email, String rawPassword) {
        validateCredentials("Restaurant", email, rawPassword);
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant account not found."));
        ensureEmailAvailable(email, restaurant.getEmail(), null);
        restaurant.setEmail(email.trim().toLowerCase(Locale.ROOT));
        restaurant.setPassword(passwordEncoder.encode(rawPassword));
        restaurantRepository.save(restaurant);
    }

    @Transactional
    public void assignDriverCredentials(long id, String email, String rawPassword) {
        validateCredentials("Delivery partner", email, rawPassword);
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Delivery partner account not found."));
        ensureEmailAvailable(email, null, driver.getEmail());
        driver.setEmail(email.trim().toLowerCase(Locale.ROOT));
        driver.setPassword(passwordEncoder.encode(rawPassword));
        driverRepository.save(driver);
    }

    public boolean matchesPassword(String rawPassword, String encodedPassword) {
        return encodedPassword != null && passwordEncoder.matches(rawPassword, encodedPassword);
    }

    @Transactional
    public Restaurant createRestaurant(String name, String address, String email,
            String rawPassword, double longitude, double latitude) {
        validateCredentials(name, email, rawPassword);
        ensureEmailAvailable(email, null, null);
        Restaurant restaurant = new Restaurant();
        restaurant.setName(name);
        restaurant.setAddress(address);
        restaurant.setEmail(email.trim().toLowerCase(Locale.ROOT));
        restaurant.setPassword(passwordEncoder.encode(rawPassword));
        restaurant.setLocation(new org.locationtech.jts.geom.GeometryFactory(
                new org.locationtech.jts.geom.PrecisionModel(), 4326)
                .createPoint(new org.locationtech.jts.geom.Coordinate(longitude, latitude)));
        return restaurantRepository.save(restaurant);
    }

    @Transactional
    public Driver createDriver(String name, String phone, String email, String rawPassword) {
        validateCredentials(name, email, rawPassword);
        ensureEmailAvailable(email, null, null);
        Driver driver = new Driver();
        driver.setName(name);
        driver.setPhone(phone);
        driver.setEmail(email.trim().toLowerCase(Locale.ROOT));
        driver.setPassword(passwordEncoder.encode(rawPassword));
        return driverRepository.save(driver);
    }

    private void ensureEmailAvailable(String email, String restaurantEmailToIgnore, String driverEmailToIgnore) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        Restaurant existingRestaurant = restaurantRepository.findByEmail(normalizedEmail);
        Driver existingDriver = driverRepository.findByEmail(normalizedEmail).orElse(null);
        if ((existingRestaurant != null && !normalizedEmail.equals(restaurantEmailToIgnore))
                || (existingDriver != null && !normalizedEmail.equals(driverEmailToIgnore))) {
            throw new IllegalArgumentException("An account already uses that email address.");
        }
    }

    private static void validateCredentials(String name, String email, String password) {
        if (name == null || name.isBlank() || email == null || email.isBlank()
                || password == null || password.length() < 8) {
            throw new IllegalArgumentException("Name and email are required; password must be at least 8 characters.");
        }
    }
}
