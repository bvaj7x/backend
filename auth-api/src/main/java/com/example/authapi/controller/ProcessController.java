package com.example.authapi.controller;

import com.example.authapi.dto.ProcessRequest;
import com.example.authapi.dto.ProcessResponse;
import com.example.authapi.service.ProcessService;
import com.example.authapi.service.UserService;
import com.example.authapi.user.UserEntity;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProcessController {
  private final ProcessService processService;
  private final UserService userService;

  public ProcessController(ProcessService processService, UserService userService) {
    this.processService = processService;
    this.userService = userService;
  }

  @PostMapping("/process")
  public ProcessResponse process(
      @Valid @RequestBody ProcessRequest request, Authentication authentication) {
    String email = (String) authentication.getPrincipal();
    UserEntity user = userService.findByEmail(email);
    return processService.processAndSave(user, request.text());
  }
}
