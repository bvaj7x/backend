package com.example.dataapi.controller;

import com.example.dataapi.dto.TransformRequest;
import com.example.dataapi.dto.TransformResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class TransformController {
  private final String internalToken;

  public TransformController(@Value("${app.internal-token}") String internalToken) {
    this.internalToken = internalToken;
  }

  @PostMapping("/transform")
  public TransformResponse transform(
      @RequestHeader(value = "X-Internal-Token", required = false) String receivedToken,
      @Valid @RequestBody TransformRequest request) {
    if (receivedToken == null || !internalToken.equals(receivedToken)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid internal token");
    }
    String result = new StringBuilder(request.text()).reverse().toString().toUpperCase();
    return new TransformResponse(result);
  }
}
