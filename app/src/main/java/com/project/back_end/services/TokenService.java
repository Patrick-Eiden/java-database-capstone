package com.project.back_end.services;

import com.project.back_end.models.Admin;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class TokenService {

    @Value("${jwt.secret}")
    private String jwtSecret;

    private SecretKey signingKey;

    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Autowired
    public TokenService(AdminRepository adminRepository,
                        DoctorRepository doctorRepository,
                        PatientRepository patientRepository) {
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    @PostConstruct
    private void init() {
        this.signingKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Generates a JWT for the given user identity (email).
     * Expires after 7 days.
     */
    public String generateToken(String identifier) {
        long now = System.currentTimeMillis();
        long sevenDaysMs = 1000L * 60 * 60 * 24 * 7;
        return Jwts.builder()
                .setSubject(identifier)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + sevenDaysMs))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extracts the identifier (email/username) from the token's subject claim.
     */
    public String extractEmail(String token) {
        Claims claims = parseClaims(token);
        return claims.getSubject();
    }

    /**
     * Validates that the token is well-formed, unexpired, and refers to an
     * existing user of the given role.
     */
    public boolean validateToken(String token, String role) {
        try {
            String identifier = extractEmail(token);
            switch (role.toLowerCase()) {
                case "admin": {
                    Admin admin = adminRepository.findByUsername(identifier);
                    return admin != null;
                }
                case "doctor": {
                    Doctor doctor = doctorRepository.findByEmail(identifier);
                    return doctor != null;
                }
                case "patient": {
                    Patient patient = patientRepository.findByEmail(identifier);
                    return patient != null;
                }
                default:
                    return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
