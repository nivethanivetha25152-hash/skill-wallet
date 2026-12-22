
package com.skillwallet.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillwallet.model.AppUser;
import com.skillwallet.repo.UserRepository;
import com.skillwallet.service.AppUserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserService users;
    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public AuthController(
            AppUserService users,
            UserRepository repo,
            PasswordEncoder encoder) {
        this.users = users;
        this.repo = repo;
        this.encoder = encoder;
    }

    // Registration
    @PostMapping("/register")
    public Map<String, Object> register(
            @RequestBody Map<String, String> body) {

        AppUser user = users.register(
            body.get("name"),
            body.get("email"),
            body.get("password")
        );

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "OTP sent to your email. Please verify.");
        response.put("email", user.email);

        return response;
    }

    // OTP verification
    @PostMapping("/verify-otp")
    public Map<String, Object> verifyOtp(
            @RequestBody Map<String, String> body) {

        AppUser user = users.verifyOtp(
            body.get("email"),
            body.get("otp")
        );

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Email verified successfully.");
        response.put("id", user.id);
        response.put("name", user.name);
        response.put("email", user.email);

        return response;
    }

    // Login
    @PostMapping("/login")
    public Map<String, Object> login(
            @RequestBody Map<String, String> body) {

        String email = body.get("email").trim().toLowerCase();

        AppUser user = repo.findByEmail(email)
            .orElseThrow(() ->
                new IllegalArgumentException("Invalid email or password.")
            );

        if (!user.emailVerified) {
            throw new IllegalArgumentException(
                "Please verify your email before login."
            );
        }

        if (user.passwordHash == null ||
                !encoder.matches(body.get("password"), user.passwordHash)) {
            throw new IllegalArgumentException(
                "Invalid email or password."
            );
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", user.id);
        response.put("name", user.name);
        response.put("email", user.email);
        response.put("photoUrl", user.photoUrl);

        return response;
    }
}
