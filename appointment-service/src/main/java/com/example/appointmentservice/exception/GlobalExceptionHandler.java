package com.example.appointmentservice.exception;

import com.example.appointmentservice.model.dto.ApiResponseError;
import com.example.appointmentservice.exception.DoctorServiceFallbackException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DoctorServiceFallbackException.class)
    public ResponseEntity<ApiResponseError> handleDoctorFallback(DoctorServiceFallbackException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(ex.getApiResponseError());
    }

    @ExceptionHandler(PatientServiceFallbackException.class)
    public ResponseEntity<ApiResponseError> handlePatientFallback(PatientServiceFallbackException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(ex.getApiResponseError());
    }
}