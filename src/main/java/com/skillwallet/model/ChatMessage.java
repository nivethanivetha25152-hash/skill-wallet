package com.skillwallet.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class ChatMessage {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public AppUser sender;
 @ManyToOne(optional=false) public AppUser receiver;
 @ManyToOne public ExchangeRequest exchangeRequest;
 @Column(nullable=false,length=3000) public String message;
 public LocalDateTime sentAt=LocalDateTime.now();
 public ChatMessage(){}
}
