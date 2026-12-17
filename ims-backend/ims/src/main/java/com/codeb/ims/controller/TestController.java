
package com.codeb.ims.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/auth/test")
    public String testAuthenticatedSession() {
        return "Success! You are authenticated and your session is active.";
    }

    @GetMapping("/api/admin/test")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminAccess() {
        return "Welcome Admin! You have full administrative access.";
    }

    @GetMapping("/api/sales/test")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALES_PERSON')")
    public String salesAccess() {
        return "Welcome Sales Person! You have sales access.";
    }
}
