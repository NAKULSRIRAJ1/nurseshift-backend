package com.shiftassistant.shift_backend.repository;

import com.shiftassistant.shift_backend.model.Patient;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface PatientRepository extends MongoRepository<Patient, String> {
	List<Patient> findByStatus(String status);
	List<Patient> findByAssignedNurse(String assignedNurse);
}
