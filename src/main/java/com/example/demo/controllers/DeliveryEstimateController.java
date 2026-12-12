package com.example.demo.controllers;

import java.util.NoSuchElementException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.DeliveryEstimate;
import com.example.demo.services.DeliveryEstimateService;
import com.example.demo.entities.User;
import com.example.demo.services.OrderServices;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/estimate-delivery")
public class DeliveryEstimateController {

    private final DeliveryEstimateService deliveryEstimateService;
    private final OrderServices orderServices;

    public DeliveryEstimateController(DeliveryEstimateService deliveryEstimateService, OrderServices orderServices) {
        this.deliveryEstimateService = deliveryEstimateService;
        this.orderServices = orderServices;
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<DeliveryEstimate> estimate(@PathVariable int orderId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !orderServices.belongsToUser(orderId, user)) {
            return ResponseEntity.status(403).build();
        }
        try {
            return ResponseEntity.ok(deliveryEstimateService.estimate(orderId));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(409).build();
        }
    }
}
