package com.skillwallet.controller;
import com.skillwallet.model.*;
import com.skillwallet.repo.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api")
public class SkillController {
 private final SkillRepository skills; private final UserRepository users; private final RequestRepository requests; private final NotificationRepository notifications;
 public SkillController(SkillRepository s,UserRepository u,RequestRepository r,NotificationRepository n){skills=s;users=u;requests=r;notifications=n;}
 @GetMapping("/skills") public List<Skill> all(@RequestParam(required=false) String q){return q==null?skills.findAll():skills.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(q,q);}
 @PostMapping("/skills") public Skill create(@RequestBody Map<String,String> b){
  Skill s=new Skill();s.teacher=users.findById(Long.valueOf(b.get("teacherId"))).orElseThrow();s.title=b.get("title");s.description=b.get("description");s.category=b.getOrDefault("category","Other");s.level=b.getOrDefault("level","Beginner");return skills.save(s);
 }
 @GetMapping("/users/{id}") public AppUser profile(@PathVariable Long id){return users.findById(id).orElseThrow();}
 @PutMapping("/users/{id}") public AppUser update(@PathVariable Long id,@RequestBody Map<String,String> b){AppUser u=users.findById(id).orElseThrow();u.bio=b.get("bio");u.skillsToTeach=b.get("skillsToTeach");u.skillsToLearn=b.get("skillsToLearn");return users.save(u);}
 @PostMapping("/requests") public ExchangeRequest request(@RequestBody Map<String,String> b){
  AppUser learner=users.findById(Long.valueOf(b.get("learnerId"))).orElseThrow();Skill skill=skills.findById(Long.valueOf(b.get("skillId"))).orElseThrow();
  ExchangeRequest r=new ExchangeRequest();r.learner=learner;r.teacher=skill.teacher;r.skill=skill;r.note=b.getOrDefault("note","I'd like to learn this skill.");r=requests.save(r);
  Notification n=new Notification();n.user=skill.teacher;n.message=learner.name+" requested to learn "+skill.title;notifications.save(n);return r;
 }
 @GetMapping("/requests/user/{id}") public List<ExchangeRequest> userRequests(@PathVariable Long id){return requests.findByLearnerIdOrTeacherId(id,id);}
 @PutMapping("/requests/{id}/{status}") public ExchangeRequest updateRequest(@PathVariable Long id,@PathVariable String status){
  ExchangeRequest r=requests.findById(id).orElseThrow();if(!List.of("ACCEPTED","REJECTED","COMPLETED").contains(status.toUpperCase()))throw new IllegalArgumentException("Unsupported status");
  r.status=status.toUpperCase();r=requests.save(r);Notification n=new Notification();n.user=r.learner;n.message="Your "+r.skill.title+" request is "+r.status.toLowerCase();notifications.save(n);return r;
 }
}
