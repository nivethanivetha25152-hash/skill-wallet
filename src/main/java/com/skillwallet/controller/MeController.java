package com.skillwallet.controller;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillwallet.repo.UserRepository;
@RestController
public class MeController {
 private final UserRepository users;
 public MeController(UserRepository users){this.users=users;}
 @GetMapping("/api/me")
 public Object me(@AuthenticationPrincipal OAuth2User principal){
  if(principal==null)return Map.of("authenticated",false);
  String email=principal.getAttribute("email");
  return users.findByEmail(email).map(u -> Map.of("authenticated",true,"id",u.id,"name",u.name,"email",u.email))
    .orElse(Map.of("authenticated",false));
 }
}
