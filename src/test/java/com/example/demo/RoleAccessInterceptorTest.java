package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.example.demo.config.RoleAccessInterceptor;
import com.example.demo.entities.Driver;

class RoleAccessInterceptorTest {

    private final RoleAccessInterceptor interceptor = new RoleAccessInterceptor();

    @Test
    void redirectsAnonymousRequestsToProtectedPages() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin/services");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals("/login", response.getRedirectedUrl());
    }

    @Test
    void deniesCustomerAccessToAdminRoutes() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin/services");
        request.getSession().setAttribute("loggedInRole", "CUSTOMER");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(403, response.getStatus());
    }

    @Test
    void restrictsDriverLocationUpdatesToTheLoggedInDriver() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/drivers/8/location");
        Driver driver = new Driver();
        driver.setId(7L);
        request.getSession().setAttribute("loggedInRole", "DRIVER");
        request.getSession().setAttribute("loggedInDriver", driver);
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(403, response.getStatus());

        request = new MockHttpServletRequest("POST", "/api/drivers/7/location");
        request.getSession().setAttribute("loggedInRole", "DRIVER");
        request.getSession().setAttribute("loggedInDriver", driver);
        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
    }
}
