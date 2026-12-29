
package com.loyaltyloop.auth.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class TestController {

    @GetMapping("/api/auth/test")
    public Map<String, String> test(Authentication authentication) {

        return Map.of(
                "message", "Authentification JWT réussie !",
                "email", authentication.getName(),
                "role", authentication.getAuthorities()
                        .iterator().next().getAuthority()
        );
    }
}
