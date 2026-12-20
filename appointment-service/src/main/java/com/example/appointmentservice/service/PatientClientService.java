package com.example.appointmentservice.service;

import com.example.appointmentservice.exception.PatientServiceFallbackException;
import com.example.appointmentservice.model.dto.ApiResponseError;
import io.github.resilience4j.retry.annotation.Retry;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PatientClientService {
    private final RestClient.Builder restClientBuilder;

    @Retry(name = "patientRetry", fallbackMethod = "getPatientFallback")
    public void validatePatientExists(Long patientId) {
        if (patientId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Patient Id cannot be null");
        }
        try {
            restClientBuilder.build()
                    .get()
                    .uri("http://patient-service/api/v1/patients/{id}", patientId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Failed to verify patient");
        }
    }

    public void getPatientFallback(Long patientId, Exception e) {
        if (e instanceof ResponseStatusException rse) {
            throw rse;
        }
        ApiResponseError error = ApiResponseError.builder()
                .message("Hiện tại không thể kiểm tra thông tin bệnh nhân, vui lòng thử lại sau vài giây")
                .status(HttpStatus.SERVICE_UNAVAILABLE.value())
                .error("Patient Service Error")
                .timestamp(LocalDateTime.now())
                .build();
        throw new PatientServiceFallbackException(error, e);
    }
}
