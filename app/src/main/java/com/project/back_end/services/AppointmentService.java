package com.project.back_end.services;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final TokenService tokenService;

    @Autowired
    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository,
                              PatientRepository patientRepository,
                              TokenService tokenService) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.tokenService = tokenService;
    }

    /**
     * Books a new appointment.
     * @return 1 on success, 0 on failure
     */
    @Transactional
    public int bookAppointment(Appointment appointment) {
        try {
            appointmentRepository.save(appointment);
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Updates an existing appointment.
     */
    @Transactional
    public ResponseWrapper updateAppointment(Appointment appointment) {
        Optional<Appointment> existing = appointmentRepository.findById(appointment.getId());
        if (existing.isEmpty()) {
            return new ResponseWrapper(404, "Appointment not found");
        }

        Appointment current = existing.get();
        if (!current.getPatient().getId().equals(appointment.getPatient().getId())) {
            return new ResponseWrapper(400, "Patient ID mismatch");
        }

        // Validate that the doctor is available at the new time
        boolean available = isDoctorAvailable(appointment.getDoctor().getId(), appointment.getAppointmentTime());
        if (!available) {
            return new ResponseWrapper(409, "Doctor not available at the selected time");
        }

        appointmentRepository.save(appointment);
        return new ResponseWrapper(200, "Appointment updated successfully");
    }

    /**
     * Cancels an appointment.
     */
    @Transactional
    public ResponseWrapper cancelAppointment(Long id, String token) {
        Optional<Appointment> existing = appointmentRepository.findById(id);
        if (existing.isEmpty()) {
            return new ResponseWrapper(404, "Appointment not found");
        }

        String email = tokenService.extractEmail(token);
        Patient patient = patientRepository.findByEmail(email);
        if (patient == null || !existing.get().getPatient().getId().equals(patient.getId())) {
            return new ResponseWrapper(403, "Unauthorized to cancel this appointment");
        }

        appointmentRepository.deleteById(id);
        return new ResponseWrapper(200, "Appointment cancelled successfully");
    }

    /**
     * Returns all appointments for a doctor on a given date, optionally filtered by patient name.
     */
    @Transactional
    public Map<String, Object> getAppointment(String pname, LocalDate date, String token) {
        Map<String, Object> response = new HashMap<>();
        String email = tokenService.extractEmail(token);
        Doctor doctor = doctorRepository.findByEmail(email);

        if (doctor == null) {
            response.put("message", "Doctor not found");
            return response;
        }

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);

        List<Appointment> appointments;
        if (pname == null || pname.isBlank() || pname.equalsIgnoreCase("null")) {
            appointments = appointmentRepository
                    .findByDoctorIdAndAppointmentTimeBetween(doctor.getId(), start, end);
        } else {
            appointments = appointmentRepository
                    .findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(
                            doctor.getId(), pname, start, end);
        }

        List<AppointmentDTO> dtos = appointments.stream()
                .map(AppointmentDTO::fromEntity)
                .collect(Collectors.toList());

        response.put("appointments", dtos);
        return response;
    }

    private boolean isDoctorAvailable(Long doctorId, LocalDateTime time) {
        LocalDateTime start = time.minusMinutes(59);
        LocalDateTime end = time.plusMinutes(59);
        List<Appointment> conflicts = appointmentRepository
                .findByDoctorIdAndAppointmentTimeBetween(doctorId, start, end);
        return conflicts.isEmpty();
    }

    public static class ResponseWrapper {
        public final int status;
        public final String message;

        public ResponseWrapper(int status, String message) {
            this.status = status;
            this.message = message;
        }
    }
}
