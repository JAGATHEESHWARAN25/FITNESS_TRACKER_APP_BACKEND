package com.examly.springapp;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.examly.springapp.model.Role;
import com.examly.springapp.model.User;
import com.examly.springapp.repository.UserRepository;

@Configuration
public class DataLoader {

  @Autowired private UserRepository userRepository;
  @Autowired private PasswordEncoder passwordEncoder;

  @PostConstruct
  public void init() {
    if (!userRepository.existsByUsername("admin")) {
      User u = new User();
      u.setUsername("admin");
      u.setEmail("admin@example.com");
      u.setFullName("Admin User");
      u.setPhone("7777777777");
      u.setPassword(passwordEncoder.encode("admin123"));
      u.setRole(Role.ADMIN);
      userRepository.save(u);
    }
    if (!userRepository.existsByUsername("trainer")) {
      User u = new User();
      u.setUsername("trainer");
      u.setEmail("trainer@example.com");
      u.setFullName("Trainer User");
      u.setPhone("9999999999");
      u.setPassword(passwordEncoder.encode("pass"));
      u.setRole(Role.TRAINER);
      userRepository.save(u);
    }
    if (!userRepository.existsByUsername("member")) {
      User u = new User();
      u.setUsername("member");
      u.setEmail("member@example.com");
      u.setFullName("Member User");
      u.setPhone("8888888888");
      u.setPassword(passwordEncoder.encode("pass"));
      u.setRole(Role.MEMBER);
      userRepository.save(u);
    }
  }
}
