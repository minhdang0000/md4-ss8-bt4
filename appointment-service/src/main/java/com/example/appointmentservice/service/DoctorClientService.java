package com.example.appointmentservice.service;

import com.example.appointmentservice.exception.DoctorServiceFallbackException;
import com.example.appointmentservice.model.dto.ApiResponseError;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DoctorClientService {
    private final RestClient.Builder restClientBuilder;

    @CircuitBreaker(name = "doctorServiceCB", fallbackMethod = "fallbackValidateDoctor")
    public void validateDoctorExists(Long doctorId) {
        if (doctorId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Doctor Id cannot be null");
        }
        try {
            restClientBuilder.build()
                    .get()
                    .uri("http://doctor-service/api/v1/doctors/{id}", doctorId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found");
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Failed to verify doctor");
        }
    }

    public void getDoctorFallback(Exception e) {
        if (e instanceof ResponseStatusException rse && rse.getStatusCode() == HttpStatus.NOT_FOUND) {
            throw rse;
        }
        ApiResponseError error = ApiResponseError.builder()
                .message("Hiện tại không thể kiểm tra thông tin bác sĩ, vui lòng thử lại sau vài giây")
                .status(HttpStatus.SERVICE_UNAVAILABLE.value())
                .error("Doctor Service Error")
                .timestamp(LocalDateTime.now())
                .build();
        throw new DoctorServiceFallbackException(error, e);
    }
}