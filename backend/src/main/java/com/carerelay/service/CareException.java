package com.carerelay.service;

/** A ward rule was broken, for example acknowledging a handoff that was never submitted. */
public class CareException extends RuntimeException {
    public CareException(String message) { super(message); }
}
