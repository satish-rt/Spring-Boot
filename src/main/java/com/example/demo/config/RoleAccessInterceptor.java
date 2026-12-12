package com.example.demo.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.demo.entities.Driver;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class RoleAccessInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String requiredRole = requiredRole(path);
        if (requiredRole == null) {
            return true;
        }

        HttpSession session = request.getSession(false);
        String role = session == null ? null : (String) session.getAttribute("loggedInRole");
        if (requiredRole.equals(role)) {
            if (path.startsWith("/api/drivers/")) {
                Driver driver = (Driver) session.getAttribute("loggedInDriver");
                String[] parts = path.split("/");
                if (driver != null && parts.length > 3
                        && Long.toString(driver.getId()).equals(parts[3])) {
                    return true;
                }
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return false;
            }
            return true;
        }
        if (role != null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } else if (path.startsWith("/api/")) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
        return false;
    }

    private static String requiredRole(String path) {
        if (path.equals("/admin/services") || path.startsWith("/admin/restaurants")
                || path.startsWith("/admin/drivers") || path.equals("/addAdmin")
                || path.equals("/addingAdmin") || path.startsWith("/updateAdmin/")
                || path.startsWith("/updatingAdmin/") || path.startsWith("/deleteAdmin/")
                || path.equals("/addProduct") || path.equals("/addingProduct")
                || path.startsWith("/updateProduct/") || path.startsWith("/updatingProduct/")
                || path.startsWith("/deleteProduct/") || path.equals("/addUser")
                || path.equals("/addingUser") || path.startsWith("/updateUser/")
                || path.startsWith("/updatingUser/") || path.startsWith("/deleteUser/")) {
            return "ADMIN";
        }
        if (path.startsWith("/restaurant/")) {
            return "RESTAURANT";
        }
        if (path.startsWith("/delivery/") || path.startsWith("/api/drivers/")) {
            return "DRIVER";
        }
        if (path.startsWith("/api/orders/") || path.startsWith("/estimate-delivery/")) {
            return "CUSTOMER";
        }
        if (path.equals("/dashboard") || path.startsWith("/cart/")
                || path.equals("/cart") || path.equals("/product/order")
                || path.equals("/product/search") || path.equals("/product/back")) {
            return "CUSTOMER";
        }
        return null;
    }
}
