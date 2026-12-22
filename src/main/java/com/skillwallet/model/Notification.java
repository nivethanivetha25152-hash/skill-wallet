
package com.skillwallet.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    public AppUser user;

    @Column(nullable = false, length = 1000)
    public String message;

    @Column(name = "is_read")
    public boolean read = false;

    public LocalDateTime createdAt = LocalDateTime.now();

    public Notification() {
    }
}
