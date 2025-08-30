package com.hospital.repository;

import com.hospital.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    
    List<Patient> findByFirstNameContainingIgnoreCase(String firstName);
    
    List<Patient> findByLastNameContainingIgnoreCase(String lastName);
    
    List<Patient> findByPhone(String phone);
    
    List<Patient> findByEmail(String email);
    
    List<Patient> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);
}
