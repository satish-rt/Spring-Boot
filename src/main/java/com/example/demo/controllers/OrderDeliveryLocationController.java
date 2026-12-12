package com.example.demo.controllers;

import java.util.NoSuchElementException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.DeliveryLocation;
import com.example.demo.entities.User;
import com.example.demo.services.DeliveryEstimateService;
import com.example.demo.services.OrderServices;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/orders")
public class OrderDeliveryLocationController {

    private final DeliveryEstimateService deliveryEstimateService;
    private final OrderServices orderServices;

    public OrderDeliveryLocationController(DeliveryEstimateService deliveryEstimateService,
            OrderServices orderServices) {
        this.deliveryEstimateService = deliveryEstimateService;
        this.orderServices = orderServices;
    }

    @PutMapping("/{orderId}/delivery-location")
    public ResponseEntity<Void> updateDeliveryLocation(@PathVariable int orderId,
            @RequestBody DeliveryLocation location, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !orderServices.belongsToUser(orderId, user)) {
            return ResponseEntity.status(403).build();
        }
        if (!location.isValid()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            deliveryEstimateService.updateDeliveryLocation(orderId, location);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException ex) {
            return ResponseEntity.notFound().build();
        }
    }
}
