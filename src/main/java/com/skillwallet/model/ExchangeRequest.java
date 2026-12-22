package com.skillwallet.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class ExchangeRequest {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public AppUser learner;
 @ManyToOne(optional=false) public AppUser teacher;
 @ManyToOne(optional=false) public Skill skill;
 public String status="PENDING";
 @Column(length=1000) public String note;
 public LocalDateTime createdAt=LocalDateTime.now();
 public ExchangeRequest(){}
}
