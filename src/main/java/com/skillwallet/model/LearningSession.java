package com.skillwallet.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class LearningSession {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public ExchangeRequest exchangeRequest;
 public LocalDateTime scheduledAt;
 public String meetingLink;
 public String status="SCHEDULED";
 public LearningSession(){}
}
