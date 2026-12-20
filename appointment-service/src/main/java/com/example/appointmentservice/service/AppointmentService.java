package com.example.appointmentservice.service;

import com.example.appointmentservice.model.dto.AppointmentRequest;
import com.example.appointmentservice.model.entity.Appointment;
import com.example.appointmentservice.model.entity.AppointmentStatus;
import com.example.appointmentservice.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final RestClient.Builder restClientBuilder;
    private final DoctorClientService doctorClientService;
    private final PatientClientService patientClientService;

    public Appointment createAppointment(AppointmentRequest request) {
        patientClientService.validatePatientExists(request.getPatientId());
        doctorClientService.validateDoctorExists(request.getDoctorId());
        AppointmentStatus appointmentStatus;
        if (request.getStatus() != null) {
            appointmentStatus = request.getStatus();
        } else {
            appointmentStatus = AppointmentStatus.PENDING;
        }
        Appointment appointment = Appointment.builder()
                .patientId(request.getPatientId())
                .doctorId(request.getDoctorId())
                .appointmentDate(request.getAppointmentDate())
                .reason(request.getReason())
                .status(appointmentStatus)
                .build();
        return appointmentRepository.save(appointment);
    }

    private void validatePatientExists(Long patientId) {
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
}
