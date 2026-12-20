package com.example.appointmentservice.model.dto;

import java.time.LocalDateTime;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponseError {
    private String message;
    private int status;
    private String error;
    private LocalDateTime timestamp;
}
