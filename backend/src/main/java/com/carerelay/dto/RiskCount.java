package com.carerelay.dto;

/** Count of patients per status for the donut chart. */
public record RiskCount(String label, String level, int count, double dash, double offset) { }
