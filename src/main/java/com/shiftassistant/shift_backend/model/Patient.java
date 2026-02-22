package com.shiftassistant.shift_backend.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "patients")
public class Patient {

    @Id
    private String id;

    private String name;
    private Integer age;  // ✅ changed from int
    private String disease;
    private String status;
    private String admittedBy;
    private String medicines;

    private String assignedNurse;              // ✅ current nurse
    private List<NurseHistory> nurseHistory;   // ✅ full history tracking

    public Patient() {}

    public Patient(String name, Integer age, String disease,
                   String status, String admittedBy) {
        this.name = name;
        this.age = age;
        this.disease = disease;
        this.status = status;
        this.admittedBy = admittedBy;
    }

    // Getters and Setters

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getDisease() { return disease; }
    public void setDisease(String disease) { this.disease = disease; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAdmittedBy() { return admittedBy; }
    public void setAdmittedBy(String admittedBy) { this.admittedBy = admittedBy; }

    public String getMedicines() { return medicines; }
    public void setMedicines(String medicines) { this.medicines = medicines; }

    public String getAssignedNurse() { return assignedNurse; }
    public void setAssignedNurse(String assignedNurse) {
        this.assignedNurse = assignedNurse;
    }

    public List<NurseHistory> getNurseHistory() { return nurseHistory; }
    public void setNurseHistory(List<NurseHistory> nurseHistory) {
        this.nurseHistory = nurseHistory;
    }
}