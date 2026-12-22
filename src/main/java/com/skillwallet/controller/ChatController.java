package com.skillwallet.controller;
import com.skillwallet.model.*;
import com.skillwallet.repo.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/chat")
public class ChatController {
 private final MessageRepository messages;private final RequestRepository requests;private final UserRepository users;
 public ChatController(MessageRepository m,RequestRepository r,UserRepository u){messages=m;requests=r;users=u;}
 @GetMapping("/{requestId}") public List<ChatMessage> messages(@PathVariable Long requestId){return messages.findByExchangeRequestIdOrderBySentAtAsc(requestId);}
 @PostMapping("/{requestId}") public ChatMessage send(@PathVariable Long requestId,@RequestBody Map<String,String> b){
  ExchangeRequest r=requests.findById(requestId).orElseThrow();
  if(!"ACCEPTED".equals(r.status))throw new IllegalStateException("Chat opens after the teacher accepts the request.");
  ChatMessage m=new ChatMessage();m.exchangeRequest=r;m.sender=users.findById(Long.valueOf(b.get("senderId"))).orElseThrow();
  m.receiver=m.sender.id.equals(r.learner.id)?r.teacher:r.learner;m.message=b.get("message");return messages.save(m);
 }
}
