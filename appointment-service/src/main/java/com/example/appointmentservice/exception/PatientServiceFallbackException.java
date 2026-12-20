package com.example.appointmentservice.exception;

import com.example.appointmentservice.model.dto.ApiResponseError;
import lombok.Getter;

@Getter
public class PatientServiceFallbackException extends RuntimeException {
    private final ApiResponseError apiResponseError;

    public PatientServiceFallbackException(ApiResponseError apiResponseError, Throwable cause) {
        super(apiResponseError.getMessage(), cause);
        this.apiResponseError = apiResponseError;
    }
}
