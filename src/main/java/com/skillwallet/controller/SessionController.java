package com.skillwallet.controller;
import com.skillwallet.model.*;
import com.skillwallet.repo.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;
@RestController @RequestMapping("/api/sessions")
public class SessionController {
 private final SessionRepository sessions;private final RequestRepository requests;
 public SessionController(SessionRepository s,RequestRepository r){sessions=s;requests=r;}
 @PostMapping public LearningSession book(@RequestBody Map<String,String> b){
  ExchangeRequest r=requests.findById(Long.valueOf(b.get("requestId"))).orElseThrow();
  if(!"ACCEPTED".equals(r.status))throw new IllegalStateException("Accept the request before booking.");
  LearningSession s=new LearningSession();s.exchangeRequest=r;s.scheduledAt=LocalDateTime.parse(b.get("scheduledAt"));s.meetingLink=b.get("meetingLink");return sessions.save(s);
 }
 @GetMapping("/request/{id}") public List<LearningSession> list(@PathVariable Long id){return sessions.findByExchangeRequestId(id);}
}
