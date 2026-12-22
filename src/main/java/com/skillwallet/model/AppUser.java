
package com.skillwallet.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String name;

    @Column(nullable = false, unique = true)
    public String email;

    public String passwordHash;

    public String photoUrl;

    @Column(length = 1000)
    public String bio;

    public String skillsToTeach;

    public String skillsToLearn;

    public int walletPoints = 10;

    public LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    public boolean emailVerified = false;

    public String verificationOtp;

    public LocalDateTime otpExpiry;

    public AppUser() {
    }
}
