package com.example.demo.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Locale;

import com.example.demo.entities.Driver;
import com.example.demo.entities.OrderStatus;
import com.example.demo.entities.Orders;
import com.example.demo.entities.Restaurant;
import com.example.demo.services.OrderServices;
import com.example.demo.services.OrderStateService;
import com.example.demo.services.PartnerAccountService;
import com.example.demo.services.DriverLocationService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PartnerPortalController {

    private final PartnerAccountService accountService;
    private final OrderServices orderServices;
    private final OrderStateService orderStateService;
    private final DriverLocationService driverLocationService;

    public PartnerPortalController(PartnerAccountService accountService,
            OrderServices orderServices, OrderStateService orderStateService,
            DriverLocationService driverLocationService) {
        this.accountService = accountService;
        this.orderServices = orderServices;
        this.orderStateService = orderStateService;
        this.driverLocationService = driverLocationService;
    }

    @PostMapping("/partnerLogin")
    public String partnerLogin(@RequestParam String role, @RequestParam String email,
            @RequestParam String password, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if ("RESTAURANT".equals(role)) {
            Restaurant restaurant = accountService.findRestaurant(normalizedEmail);
            if (restaurant != null && accountService.matchesPassword(password, restaurant.getPassword())) {
                startSession(request, "loggedInRestaurant", restaurant, "RESTAURANT");
                return "redirect:/restaurant/dashboard";
            }
        } else if ("DRIVER".equals(role)) {
            Driver driver = accountService.findDriver(normalizedEmail);
            if (driver != null && accountService.matchesPassword(password, driver.getPassword())) {
                startSession(request, "loggedInDriver", driver, "DRIVER");
                return "redirect:/delivery/dashboard";
            }
        }
        if ("RESTAURANT".equals(role)) {
            redirectAttributes.addFlashAttribute("partnerError", "Invalid email or password.");
            return "redirect:/login/restaurant";
        }
        if ("DRIVER".equals(role)) {
            redirectAttributes.addFlashAttribute("partnerError", "Invalid email or password.");
            return "redirect:/login/delivery";
        }
        return "redirect:/login";
    }

    @GetMapping("/restaurant/dashboard")
    public String restaurantDashboard(HttpSession session, Model model) {
        Restaurant restaurant = (Restaurant) session.getAttribute("loggedInRestaurant");
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("orders", orderServices.getOrdersForRestaurant(restaurant));
        return "Restaurant_Dashboard";
    }

    @PostMapping("/restaurant/orders/{orderId}/status")
    public String updateRestaurantOrder(@PathVariable int orderId,
            @RequestParam OrderStatus status, HttpSession session) {
        Restaurant restaurant = (Restaurant) session.getAttribute("loggedInRestaurant");
        Orders order = orderServices.getOrder(orderId);
        if (order == null || order.getRestaurant() == null
                || !restaurant.getId().equals(order.getRestaurant().getId())
                || (status != OrderStatus.CONFIRMED && status != OrderStatus.PREPARING)) {
            return "redirect:/restaurant/dashboard";
        }
        if (status == OrderStatus.PREPARING && order.getStatus() == OrderStatus.PLACED) {
            orderStateService.transition(orderId, OrderStatus.CONFIRMED);
            orderStateService.transition(orderId, OrderStatus.PREPARING);
        } else {
            orderStateService.transition(orderId, status);
        }
        return "redirect:/restaurant/dashboard";
    }

    @GetMapping("/delivery/dashboard")
    public String deliveryDashboard(HttpSession session, Model model) {
        Driver driver = (Driver) session.getAttribute("loggedInDriver");
        model.addAttribute("driver", driver);
        model.addAttribute("orders", orderServices.getOrdersForDriver(driver));
        model.addAttribute("availableOrders", orderServices.getUnassignedOrders());
        return "Delivery_Dashboard";
    }

    @PostMapping("/delivery/orders/{orderId}/claim")
    public String claimOrder(@PathVariable int orderId, HttpSession session,
            RedirectAttributes redirectAttributes) {
        Driver driver = (Driver) session.getAttribute("loggedInDriver");
        try {
            session.setAttribute("loggedInDriver", orderServices.claimOrder(orderId, driver));
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("claimError", ex.getMessage());
        }
        return "redirect:/delivery/dashboard";
    }

    @PostMapping("/delivery/orders/{orderId}/status")
    public String updateDeliveryOrder(@PathVariable int orderId,
            @RequestParam OrderStatus status, HttpSession session) {
        Driver driver = (Driver) session.getAttribute("loggedInDriver");
        Orders order = orderServices.getOrder(orderId);
        if (order == null || order.getDriver() == null
                || !driver.getId().equals(order.getDriver().getId())
                || (status != OrderStatus.OUT_FOR_DELIVERY && status != OrderStatus.DELIVERED)) {
            return "redirect:/delivery/dashboard";
        }
        orderStateService.transition(orderId, status);
        driver.setStatus(status == OrderStatus.DELIVERED
                ? Driver.Status.AVAILABLE : Driver.Status.DELIVERING);
        accountService.saveDriver(driver);
        return "redirect:/delivery/dashboard";
    }

    @PostMapping("/delivery/availability")
    public String updateAvailability(@RequestParam double longitude, @RequestParam double latitude,
            HttpSession session) {
        if (!Double.isFinite(longitude) || !Double.isFinite(latitude)
                || longitude < -180 || longitude > 180 || latitude < -90 || latitude > 90) {
            return "redirect:/delivery/dashboard?locationError";
        }
        Driver driver = (Driver) session.getAttribute("loggedInDriver");
        if (driver.getStatus() == Driver.Status.ASSIGNED || driver.getStatus() == Driver.Status.DELIVERING) {
            return "redirect:/delivery/dashboard?availabilityError";
        }
        driverLocationService.updateLocation(driver.getId(), longitude, latitude);
        driver.setStatus(Driver.Status.AVAILABLE);
        accountService.saveDriver(driver);
        return "redirect:/delivery/dashboard?online";
    }

    private static void startSession(HttpServletRequest request, String attribute,
            Object account, String role) {
        HttpSession previousSession = request.getSession(false);
        if (previousSession != null) {
            previousSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(attribute, account);
        session.setAttribute("loggedInRole", role);
    }
}
