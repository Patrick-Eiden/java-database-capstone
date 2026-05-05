package com.project.back_end.services;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    @Autowired
    public DoctorService(DoctorRepository doctorRepository,
                         AppointmentRepository appointmentRepository,
                         TokenService tokenService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    /**
     * Returns the list of free time slots for the given doctor on the given date.
     */
    @Transactional
    public List<String> getDoctorAvailability(Long doctorId, LocalDate date) {
        Optional<Doctor> opt = doctorRepository.findById(doctorId);
        if (opt.isEmpty()) {
            return Collections.emptyList();
        }

        Doctor doctor = opt.get();
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);

        List<Appointment> booked = appointmentRepository
                .findByDoctorIdAndAppointmentTimeBetween(doctorId, start, end);

        Set<String> bookedSlots = booked.stream()
                .map(a -> a.getAppointmentTime().toLocalTime().toString().substring(0, 5)
                        + "-"
                        + a.getEndTime().toLocalTime().toString().substring(0, 5))
                .collect(Collectors.toSet());

        return doctor.getAvailableTimes().stream()
                .filter(slot -> !bookedSlots.contains(slot))
                .collect(Collectors.toList());
    }

    public List<Doctor> getDoctors() {
        return doctorRepository.findAll();
    }

    /**
     * @return 1 = saved, -1 = already exists, 0 = error
     */
    public int saveDoctor(Doctor doctor) {
        try {
            Doctor existing = doctorRepository.findByEmail(doctor.getEmail());
            if (existing != null) return -1;

            doctor.setPassword(BCrypt.hashpw(doctor.getPassword(), BCrypt.gensalt()));
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * @return 1 = updated, -1 = not found, 0 = error
     */
    public int updateDoctor(Doctor doctor) {
        try {
            if (!doctorRepository.existsById(doctor.getId())) return -1;
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * @return 1 = deleted, -1 = not found, 0 = error
     */
    @Transactional
    public int deleteDoctor(Long id) {
        try {
            if (!doctorRepository.existsById(id)) return -1;
            appointmentRepository.deleteAllByDoctorId(id);
            doctorRepository.deleteById(id);
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Validates doctor login credentials and returns a JWT on success.
     */
    public ResponseEntity<Map<String, String>> validateDoctor(Login login) {
        Map<String, String> response = new HashMap<>();
        Doctor doctor = doctorRepository.findByEmail(login.getEmail());

        if (doctor == null) {
            response.put("message", "Doctor not found");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        if (!BCrypt.checkpw(login.getPassword(), doctor.getPassword())) {
            response.put("message", "Invalid credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        String token = tokenService.generateToken(doctor.getEmail());
        response.put("token", token);
        return ResponseEntity.ok(response);
    }

    /**
     * Filter doctors by name, specialty and time-of-day (AM/PM).
     */
    public Map<String, Object> filterDoctorsByNameSpecialtyAndTime(String name,
                                                                   String specialty,
                                                                   String amOrPm) {
        Map<String, Object> response = new HashMap<>();
        String n = "null".equalsIgnoreCase(name) ? null : name;
        String s = "null".equalsIgnoreCase(specialty) ? null : specialty;

        List<Doctor> doctors;
        if (n != null && s != null) {
            doctors = doctorRepository
                    .findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(n, s);
        } else if (n != null) {
            doctors = doctorRepository.findByNameLike("%" + n + "%");
        } else if (s != null) {
            doctors = doctorRepository.findBySpecialtyIgnoreCase(s);
        } else {
            doctors = doctorRepository.findAll();
        }

        if (!"null".equalsIgnoreCase(amOrPm) && amOrPm != null) {
            doctors = filterByAmOrPm(doctors, amOrPm);
        }

        response.put("doctors", doctors);
        return response;
    }

    private List<Doctor> filterByAmOrPm(List<Doctor> doctors, String amOrPm) {
        return doctors.stream()
                .filter(d -> d.getAvailableTimes().stream().anyMatch(slot -> {
                    int hour = Integer.parseInt(slot.substring(0, 2));
                    return amOrPm.equalsIgnoreCase("AM") ? hour < 12 : hour >= 12;
                }))
                .collect(Collectors.toList());
    }
}
