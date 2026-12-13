package com.example.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.AppUser;
import com.example.demo.repository.UserRepository;

@RestController
public class MeController {

    private final UserRepository users;

    public MeController(UserRepository users) {
        this.users = users;
    }

    public record MeResponse(Long id, String username, String fullName, String role) {
    }

    @GetMapping("/api/me")
    public MeResponse me(Authentication auth) {
        AppUser u = users.findByUsername(auth.getName()).orElseThrow();
        return new MeResponse(u.getId(), u.getUsername(), u.getFullName(), u.getRole().name());
    }
}