package com.project.back_end.repo;

import com.project.back_end.models.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /**
     * Look up a patient by email (used during login and JWT extraction).
     */
    Patient findByEmail(String email);

    /**
     * Look up a patient by either email OR phone — useful for duplicate checks
     * during patient registration.
     */
    Patient findByEmailOrPhone(String email, String phone);
}
