package com.example.doctorservice.service;

import com.example.doctorservice.model.dto.DoctorRequest;
import com.example.doctorservice.model.dto.DoctorResponse;
import com.example.doctorservice.model.entity.Doctor;
import com.example.doctorservice.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@RequiredArgsConstructor
@Service
public class DoctorService {
    private final DoctorRepository doctorRepository;

    public List<DoctorResponse> getAllDoctors(){
        return doctorRepository.findAll()
                .stream()
                .map(this::toDoctorResponse)
                .toList();
    }

    public List<DoctorResponse> searchDoctors(String name) {
        String keyword = name == null ? "" : name.trim().toLowerCase();
        return doctorRepository.findAll()
                .stream()
                .filter(doctor -> doctor.getName() != null && doctor.getName().toLowerCase().contains(keyword))
                .map(this::toDoctorResponse)
                .toList();
    }

    public Doctor createDoctor(DoctorRequest request){
        Doctor createdDoctor = Doctor.builder()
                .name(request.getName())
                .specialization(request.getSpecialization())
                .experienceYears(request.getExperienceYears())
                .email(request.getEmail())
                .status(request.getStatus())
                .build();
        return doctorRepository.save(createdDoctor);
    }

    private DoctorResponse toDoctorResponse(Doctor doctor){
        return DoctorResponse.builder()
                .id(doctor.getId())
                .name(doctor.getName())
                .specialization(doctor.getSpecialization())
                .build();
    }
}
