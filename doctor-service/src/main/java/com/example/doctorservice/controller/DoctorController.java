package com.example.doctorservice.controller;

import com.example.doctorservice.model.dto.DoctorRequest;
import com.example.doctorservice.model.dto.DoctorResponse;
import com.example.doctorservice.model.dto.RateLimitResponse;
import com.example.doctorservice.model.entity.Doctor;
import com.example.doctorservice.repository.DoctorRepository;
import com.example.doctorservice.service.DoctorService;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
public class DoctorController {
    private final DoctorService doctorService;
    @GetMapping
    public ResponseEntity<List<DoctorResponse>> getAllDoctors(){
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }
    @GetMapping("/search")
    @RateLimiter(name = "searchDoctorLimit", fallbackMethod = "searchDoctorsFallback")
    public ResponseEntity<?> searchDoctors(@RequestParam String name) {
        return ResponseEntity.ok(doctorService.searchDoctors(name));
    }

    @PostMapping
    public ResponseEntity<Doctor> createDoctor(@RequestBody DoctorRequest doctorRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.createDoctor(doctorRequest));
    }

    public ResponseEntity<RateLimitResponse> searchDoctorsFallback(String name, RequestNotPermitted ex) {
        RateLimitResponse response = RateLimitResponse.builder()
                .data("Bạn đã gửi quá 5 request mỗi 10 giây")
                .message("Error")
                .status(HttpStatus.TOO_MANY_REQUESTS.value())
                .build();
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
    }
}
