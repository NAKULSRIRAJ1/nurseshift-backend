package com.shiftassistant.shift_backend.controller;

import com.shiftassistant.shift_backend.model.Patient;
import com.shiftassistant.shift_backend.model.ShiftReport;
import com.shiftassistant.shift_backend.model.User;
import com.shiftassistant.shift_backend.model.NurseHistory;
import com.shiftassistant.shift_backend.repository.PatientRepository;
import com.shiftassistant.shift_backend.repository.ShiftReportRepository;
import com.shiftassistant.shift_backend.repository.UserRepository;
import com.shiftassistant.shift_backend.service.AiService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/api/nurse")
public class NurseController {

    private final PatientRepository patientRepository;
    private final ShiftReportRepository shiftReportRepository;
    private final AiService aiService;
    private final UserRepository userRepository;

    public NurseController(PatientRepository patientRepository,
                           ShiftReportRepository shiftReportRepository,
                           AiService aiService,
                           UserRepository userRepository) {

        this.patientRepository = patientRepository;
        this.shiftReportRepository = shiftReportRepository;
        this.aiService = aiService;
        this.userRepository = userRepository;
    }

    // =============================
    // Nurse requests patient admission
    // =============================
    @PostMapping("/patient/request-admission")
    public String requestAdmission(@RequestBody Patient patient) {

        patient.setStatus("PENDING_APPROVAL");
        patient.setAdmittedBy("NURSE");

        patientRepository.save(patient);

        return "Admission request sent to doctor";
    }

    // =============================
    // Nurse requests discharge
    // =============================
    @PostMapping("/patient/request-discharge/{id}")
    public String requestDischarge(@PathVariable String id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        if (patient.getStatus().equals("ADMITTED")) {

            patient.setStatus("DISCHARGE_PENDING");
            patientRepository.save(patient);

            return "Discharge request sent to doctor";
        }

        return "Patient not eligible for discharge request";
    }

    // =============================
    // Nurse submits shift report
    // =============================
    @PostMapping(value = "/shift/submit", consumes = "multipart/form-data")
    public String submitShift(
            @RequestParam String currentNurseUsername,
            @RequestParam String nextNurseUsername,
            @RequestParam(required = false) MultipartFile audioFile) throws IOException {

        // 🔒 Validate Current Nurse
        User currentNurse = userRepository.findByUsername(currentNurseUsername)
                .orElseThrow(() -> new RuntimeException("Current nurse not found"));

        if (!currentNurse.getRole().equalsIgnoreCase("NURSE")) {
            throw new RuntimeException("Only nurses can submit shift");
        }

        // 🔒 Validate Next Nurse
        User nextNurse = userRepository.findByUsername(nextNurseUsername)
                .orElseThrow(() -> new RuntimeException("Selected nurse does not exist"));

        if (!nextNurse.getRole().equalsIgnoreCase("NURSE")) {
            throw new RuntimeException("Selected user is not a nurse");
        }

        // ✅ Get ONLY patients assigned to current nurse
        List<Patient> currentPatients =
                patientRepository.findByAssignedNurse(currentNurseUsername);

        if (currentPatients.isEmpty()) {
            return "No patients assigned to transfer.";
        }

        StringBuilder rawSummary = new StringBuilder();

        rawSummary.append("Shift Handoff Report\n");
        rawSummary.append("From Nurse: ").append(currentNurseUsername).append("\n");
        rawSummary.append("To Nurse: ").append(nextNurseUsername).append("\n\n");

        rawSummary.append("Transferred Patients:\n");

        for (Patient p : currentPatients) {

            rawSummary.append("- ")
                    .append(p.getName())
                    .append(" | Disease: ")
                    .append(p.getDisease())
                    .append(" | Medicines Given: ")
                    .append(p.getMedicines())
                    .append("\n");

            // 🔁 Transfer patient
            p.setAssignedNurse(nextNurseUsername);

            // 📝 Update nurse history
            if (p.getNurseHistory() == null) {
                p.setNurseHistory(new ArrayList<>());
            }

            p.getNurseHistory().add(
                    new NurseHistory(nextNurseUsername, "SHIFT_HANDOVER")
            );

            patientRepository.save(p);
        }

        // 🤖 Generate AI Summary
        String aiSummary = aiService.generateSummary(
                "Generate a professional nurse-to-nurse clinical handoff strictly based on:\n\n"
                        + rawSummary.toString()
        );

        // 📝 Save Shift Report
        ShiftReport report = new ShiftReport();
        report.setFromNurse(currentNurseUsername);
        report.setAssignedTo(nextNurseUsername);
        report.setSummary(aiSummary);
        report.setSubmittedAt(LocalDateTime.now());

        // 🎵 Optional Audio Upload
        if (audioFile != null && !audioFile.isEmpty()) {

            String uploadDir = System.getProperty("user.dir")
                    + File.separator + "uploads";

            File directory = new File(uploadDir);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            String fileName = System.currentTimeMillis()
                    + "_" + audioFile.getOriginalFilename();

            File destinationFile = new File(directory, fileName);
            audioFile.transferTo(destinationFile);

            report.setAudioFilePath(destinationFile.getAbsolutePath());
        }

        shiftReportRepository.save(report);

        return "Shift successfully handed over to " + nextNurseUsername;
    }

    // =============================
    // View Reports Assigned To Nurse
    // =============================
    @GetMapping("/my-shifts/{username}")
    public List<ShiftReport> getMyShifts(@PathVariable String username) {
        return shiftReportRepository.findByAssignedTo(username);
    }

    // =============================
    // View My Patients
    // =============================
    @GetMapping("/my-patients/{username}")
    public List<Patient> getMyPatients(@PathVariable String username) {
        return patientRepository.findByAssignedNurse(username);
    }
}