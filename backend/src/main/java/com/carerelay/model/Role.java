package com.carerelay.model;

public enum Role {
    NURSE("Nurse"), HEAD_NURSE("Head Nurse"), DOCTOR("Doctor"), ADMIN("Admin");

    private final String label;
    Role(String label) { this.label = label; }
    public String getLabel() { return label; }
}
