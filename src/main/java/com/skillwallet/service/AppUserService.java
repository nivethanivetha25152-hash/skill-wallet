
package com.skillwallet.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillwallet.model.AppUser;
import com.skillwallet.repo.UserRepository;

@Service
public class AppUserService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final EmailService emailService;

    private final SecureRandom random = new SecureRandom();

    public AppUserService(
            UserRepository repo,
            PasswordEncoder encoder,
            EmailService emailService) {
        this.repo = repo;
        this.encoder = encoder;
        this.emailService = emailService;
    }

    // Register user and send OTP
    @Transactional
    public AppUser register(String name, String email, String password) {

        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                "Enter valid details. Password must contain at least 8 characters."
            );
        }

        email = email.trim().toLowerCase();

        AppUser user = repo.findByEmail(email).orElse(null);

        if (user != null && user.emailVerified) {
            throw new IllegalArgumentException(
                "Email already registered."
            );
        }

        if (user == null) {
            user = new AppUser();
            user.name = name.trim();
            user.email = email;
            user.passwordHash = encoder.encode(password);
        } else {
            // Allow unverified user to request a fresh OTP
            user.name = name.trim();
            user.passwordHash = encoder.encode(password);
        }

        String otp = String.format("%06d", random.nextInt(1000000));

        user.emailVerified = false;
        user.verificationOtp = otp;
        user.otpExpiry = LocalDateTime.now().plusMinutes(5);

        AppUser savedUser = repo.save(user);
        System.out.println("REGISTER EMAIL: " + email);
        System.out.println("OTP SENT TO: " + email);

        emailService.sendOtp(email, otp);

        return savedUser;
    }

    // Verify email OTP
    @Transactional
    public AppUser verifyOtp(String email, String otp) {

        AppUser user = repo.findByEmail(email.trim().toLowerCase())
            .orElseThrow(() ->
                new IllegalArgumentException("Email not registered.")
            );

        if (user.emailVerified) {
            throw new IllegalArgumentException(
                "Email is already verified."
            );
        }

        if (user.verificationOtp == null
                || !user.verificationOtp.equals(otp)) {
            throw new IllegalArgumentException("Invalid OTP.");
        }

        if (user.otpExpiry == null
                || LocalDateTime.now().isAfter(user.otpExpiry)) {
            throw new IllegalArgumentException(
                "OTP expired. Please register again to get a new OTP."
            );
        }

        user.emailVerified = true;
        user.verificationOtp = null;
        user.otpExpiry = null;

        return repo.save(user);
    }

    // Google login
    @Transactional
    public AppUser upsertGoogleUser(
            String name, String email, String picture) {

        return repo.findByEmail(email).orElseGet(() -> {
            AppUser user = new AppUser();
            user.name = name == null ? "Google User" : name;
            user.email = email;
            user.photoUrl = picture;
            user.emailVerified = true;

            return repo.save(user);
        });
    }

    public AppUser get(Long id) {
        return repo.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("User not found.")
            );
    }
}
