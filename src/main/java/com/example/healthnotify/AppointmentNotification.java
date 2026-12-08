package com.example.healthnotify;

public record AppointmentNotification(String patientEmail, String clinician, String startsAt, boolean consented) {
    public Decision decision() {
        return consented ? Decision.SEND : Decision.HOLD_FOR_REVIEW;
    }

    public enum Decision { SEND, HOLD_FOR_REVIEW }
}
