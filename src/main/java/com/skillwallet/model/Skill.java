package com.skillwallet.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class Skill {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public AppUser teacher;
 @Column(nullable=false) public String title;
 @Column(length=1500) public String description;
 public String level="Beginner";
 public String category="Other";
 public int pointsPerSession=5;
 public LocalDateTime createdAt=LocalDateTime.now();
 public Skill(){}
}
