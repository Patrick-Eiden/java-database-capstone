package com.project.back_end.controllers;

import com.project.back_end.models.Prescription;
import com.project.back_end.services.PrescriptionService;
import com.project.back_end.services.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${api.path}prescription")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final TokenService tokenService;

    @Autowired
    public PrescriptionController(PrescriptionService prescriptionService,
                                  TokenService tokenService) {
        this.prescriptionService = prescriptionService;
        this.tokenService = tokenService;
    }

    // ----- Save (create) a prescription -----
    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> savePrescription(
            @RequestBody @Valid Prescription prescription,
            @PathVariable String token) {

        Map<String, String> response = new HashMap<>();
        if (!tokenService.validateToken(token, "doctor")) {
            response.put("message", "Invalid or expired doctor token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        boolean saved = prescriptionService.savePrescription(prescription);
        if (saved) {
            response.put("message", "Prescription saved successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            response.put("message", "Failed to save prescription");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ----- Get prescription by appointment ID -----
    @GetMapping("/{appointmentId}/{token}")
    public ResponseEntity<Map<String, Object>> getPrescription(
            @PathVariable Long appointmentId,
            @PathVariable String token) {

        Map<String, Object> response = new HashMap<>();
        if (!tokenService.validateToken(token, "doctor")
                && !tokenService.validateToken(token, "patient")) {
            response.put("message", "Invalid or expired token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        List<Prescription> prescriptions =
                prescriptionService.getPrescriptionByAppointmentId(appointmentId);

        if (prescriptions.isEmpty()) {
            response.put("message", "No prescription found for appointment " + appointmentId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        response.put("prescription", prescriptions.get(0));
        return ResponseEntity.ok(response);
    }
}
