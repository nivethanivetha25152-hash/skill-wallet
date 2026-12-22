package com.skillwallet.controller;
import com.skillwallet.model.AppUser;import com.skillwallet.repo.UserRepository;
import org.springframework.web.bind.annotation.*;import java.util.Map;
@RestController @RequestMapping("/api/wallet")
public class WalletController {
 private final UserRepository users;public WalletController(UserRepository u){users=u;}
 @GetMapping("/{id}") public Map<String,Object> balance(@PathVariable Long id){AppUser u=users.findById(id).orElseThrow();return Map.of("points",u.walletPoints);}
 @PostMapping("/{id}/adjust") public Map<String,Object> adjust(@PathVariable Long id,@RequestBody Map<String,Integer> b){
  AppUser u=users.findById(id).orElseThrow();int delta=b.getOrDefault("points",0);
  if(u.walletPoints+delta<0)throw new IllegalArgumentException("Insufficient points");
  u.walletPoints+=delta;users.save(u);return Map.of("points",u.walletPoints);
 }
}
