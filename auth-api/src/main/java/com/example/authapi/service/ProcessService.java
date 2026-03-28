package com.example.authapi.service;

import com.example.authapi.dto.ProcessResponse;
import com.example.authapi.processing.ProcessingLogEntity;
import com.example.authapi.processing.ProcessingLogRepository;
import com.example.authapi.user.UserEntity;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.BAD_GATEWAY;

@Service
public class ProcessService {
  private final RestTemplate restTemplate;
  private final ProcessingLogRepository processingLogRepository;
  private final String dataApiBaseUrl;
  private final String internalToken;

  public ProcessService(
      RestTemplate restTemplate,
      ProcessingLogRepository processingLogRepository,
      @Value("${app.data-api.base-url}") String dataApiBaseUrl,
      @Value("${app.internal-token}") String internalToken) {
    this.restTemplate = restTemplate;
    this.processingLogRepository = processingLogRepository;
    this.dataApiBaseUrl = dataApiBaseUrl;
    this.internalToken = internalToken;
  }

  public ProcessResponse processAndSave(UserEntity user, String inputText) {
    String endpoint = dataApiBaseUrl + "/api/transform";

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("X-Internal-Token", internalToken);

    HttpEntity<TransformRequest> request = new HttpEntity<>(new TransformRequest(inputText), headers);

    ResponseEntity<ProcessResponse> response;
    try {
      response = restTemplate.postForEntity(endpoint, request, ProcessResponse.class);
    } catch (Exception e) {
      throw new ResponseStatusException(BAD_GATEWAY, "Failed to call data-api");
    }

    ProcessResponse body = response.getBody();
    if (body == null || body.result() == null) {
      throw new ResponseStatusException(BAD_GATEWAY, "Invalid response from data-api");
    }

    ProcessingLogEntity log =
        new ProcessingLogEntity(
            UUID.randomUUID(), user.getId(), inputText, body.result(), Instant.now());
    processingLogRepository.save(log);
    return body;
  }

  private record TransformRequest(String text) {}
}
