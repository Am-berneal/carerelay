package com.carerelay.dto;

/** Missed doses on one day, split by shift, for the bar chart. */
public record ShiftBar(String day, int morning, int evening, int night) { }
