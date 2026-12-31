package com.carerelay.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String uhid;

    @Column(nullable = false, length = 80)
    private String name;

    private int age;

    @Column(length = 1)
    private String gender;

    /** Bed number in the ward (1 to 12). */
    private int bedNo;

    @Column(length = 120)
    private String diagnosis;

    @Column(length = 120)
    private String allergies;

    private LocalDate admittedOn;

    @Column(length = 60)
    private String doctorName;

    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser assignedNurse;

    @Column(length = 1000)
    private String notes;

    private boolean active = true;

    protected Patient() { }

    public Patient(String uhid, String name, int age, String gender, int bedNo, String diagnosis,
                   String allergies, LocalDate admittedOn, String doctorName, AppUser assignedNurse) {
        this.uhid = uhid;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.bedNo = bedNo;
        this.diagnosis = diagnosis;
        this.allergies = allergies;
        this.admittedOn = admittedOn;
        this.doctorName = doctorName;
        this.assignedNurse = assignedNurse;
    }

    public String getInitials() {
        String[] p = name.replace(".", "").split("\\s+");
        return (p[0].substring(0, 1) + (p.length > 1 ? p[p.length - 1].substring(0, 1) : "")).toUpperCase();
    }

    public boolean hasAllergy() {
        return allergies != null && !allergies.isBlank() && !allergies.equalsIgnoreCase("none");
    }

    public Long getId() { return id; }
    public String getUhid() { return uhid; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public int getBedNo() { return bedNo; }
    public void setBedNo(int bedNo) { this.bedNo = bedNo; }
    public String getDiagnosis() { return diagnosis; }
    public String getAllergies() { return allergies; }
    public LocalDate getAdmittedOn() { return admittedOn; }
    public String getDoctorName() { return doctorName; }
    public AppUser getAssignedNurse() { return assignedNurse; }
    public void setAssignedNurse(AppUser assignedNurse) { this.assignedNurse = assignedNurse; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
