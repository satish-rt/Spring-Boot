package com.example.demo.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.services.PartnerAccountService;

@Controller
public class AdminPartnerController {

    private final PartnerAccountService accountService;

    public AdminPartnerController(PartnerAccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/admin/restaurants")
    public String createRestaurant(@RequestParam String name, @RequestParam String address,
            @RequestParam String email, @RequestParam String password,
            @RequestParam double longitude, @RequestParam double latitude,
            RedirectAttributes redirectAttributes) {
        if (!Double.isFinite(longitude) || !Double.isFinite(latitude)
                || longitude < -180 || longitude > 180 || latitude < -90 || latitude > 90) {
            redirectAttributes.addFlashAttribute("partnerAccountError", "Enter valid longitude and latitude.");
            return "redirect:/admin/services";
        }
        try {
            accountService.createRestaurant(name, address, email, password, longitude, latitude);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("partnerAccountError", ex.getMessage());
        }
        return "redirect:/admin/services";
    }

    @PostMapping("/admin/drivers")
    public String createDriver(@RequestParam String name, @RequestParam String phone,
            @RequestParam String email, @RequestParam String password,
            RedirectAttributes redirectAttributes) {
        try {
            accountService.createDriver(name, phone, email, password);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("partnerAccountError", ex.getMessage());
        }
        return "redirect:/admin/services";
    }

    @PostMapping("/admin/restaurants/{id}/credentials")
    public String assignRestaurantCredentials(@org.springframework.web.bind.annotation.PathVariable long id,
            @RequestParam String email, @RequestParam String password,
            RedirectAttributes redirectAttributes) {
        try {
            accountService.assignRestaurantCredentials(id, email, password);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("partnerAccountError", ex.getMessage());
        }
        return "redirect:/admin/services";
    }

    @PostMapping("/admin/drivers/{id}/credentials")
    public String assignDriverCredentials(@org.springframework.web.bind.annotation.PathVariable long id,
            @RequestParam String email, @RequestParam String password,
            RedirectAttributes redirectAttributes) {
        try {
            accountService.assignDriverCredentials(id, email, password);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("partnerAccountError", ex.getMessage());
        }
        return "redirect:/admin/services";
    }
}
