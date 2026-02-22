package com.shiftassistant.shift_backend.controller;

import com.shiftassistant.shift_backend.model.NurseHistory;
import com.shiftassistant.shift_backend.model.Patient;
import com.shiftassistant.shift_backend.model.User;
import com.shiftassistant.shift_backend.repository.PatientRepository;
import com.shiftassistant.shift_backend.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

    private static final Set<String> DISCHARGE_ELIGIBLE_STATUSES = Set.of("ADMITTED", "DISCHARGE_PENDING",
            "DISCHARGE_REQUESTED");

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public DoctorController(PatientRepository patientRepository,
            UserRepository userRepository) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    // =============================
    // ADD PATIENT (Direct)
    // =============================
    @PostMapping("/patient/add")
    public ResponseEntity<?> addPatient(@RequestBody Patient patient) {

        patient.setStatus("ADMITTED");
        patient.setAdmittedBy("DOCTOR");

        patientRepository.save(patient);

        return ResponseEntity.ok("Patient admitted successfully");
    }

    // =============================
    // DISCHARGE PATIENT
    // =============================
    @PostMapping("/patient/discharge/{id}")
    public String dischargePatient(@PathVariable String id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        String status = normalizeStatus(patient.getStatus());
        if (DISCHARGE_ELIGIBLE_STATUSES.contains(status)) {
            patient.setStatus("DISCHARGED");
            patientRepository.save(patient);
            return "Patient discharged successfully";
        }

        return "Patient not eligible for discharge";
    }

    // =============================
    // VIEW ALL PATIENTS
    // =============================
    @GetMapping("/patients")
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    @PostMapping("/patient/approve/{id}")
    public String approvePatient(@PathVariable String id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        if (patient.getStatus().equals("PENDING_APPROVAL")) {
            patient.setStatus("ADMITTED");
            patientRepository.save(patient);
            return "Patient approved and admitted";
        }

        return "Patient not in pending state";
    }

    @PostMapping("/patient/reject/{id}")
    public String rejectPatient(@PathVariable String id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        if (patient.getStatus().equals("PENDING_APPROVAL")) {
            patient.setStatus("REJECTED");
            patientRepository.save(patient);
            return "Patient admission rejected";
        }

        return "Patient not in pending state";
    }

    @GetMapping("/patient/pending")
    public List<Patient> getPendingPatients() {
        return patientRepository.findByStatus("PENDING_APPROVAL");
    }

    @PostMapping("/patient/assign/{patientId}")
    public String assignPatientToNurse(
            @PathVariable String patientId,
            @RequestParam String nurseUsername) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        User nurse = userRepository.findByUsername(nurseUsername)
                .orElseThrow(() -> new RuntimeException("Nurse not found"));

        if (!nurse.getRole().equalsIgnoreCase("NURSE")) {
            throw new RuntimeException("User is not a nurse");
        }
        if (!patient.getStatus().equals("ADMITTED")) {
            throw new RuntimeException("Only admitted patients can be assigned");
        }
        patient.setAssignedNurse(nurseUsername);

        if (patient.getNurseHistory() == null) {
            patient.setNurseHistory(new ArrayList<>());
        }

        patient.getNurseHistory().add(
                new NurseHistory(nurseUsername, "ASSIGNED"));

        patientRepository.save(patient);

        return "Patient assigned to nurse: " + nurseUsername;
    }

    @GetMapping("/nurses")
    public List<User> getAllNurses() {
        return userRepository.findByRole("NURSE");
    }

    @GetMapping("/nurse/{username}/patients")
    public List<Patient> getPatientsByNurse(@PathVariable String username) {
        return patientRepository.findByAssignedNurse(username);
    }

    private String normalizeStatus(String status) {
        return status == null ? "" : status.trim().toUpperCase();
    }
}
