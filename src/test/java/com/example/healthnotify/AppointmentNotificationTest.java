package com.example.healthnotify;

public final class AppointmentNotificationTest {
    public static void main(String[] args) {
        AppointmentNotification input = new AppointmentNotification("patient@example.org", "Dr. Rao", "2026-11-03T09:00:00Z", false);
        if (input.decision() != AppointmentNotification.Decision.HOLD_FOR_REVIEW) {
            throw new AssertionError("unconsented appointment must be held");
        }
        System.out.println("patient-safe decision: HOLD_FOR_REVIEW");
    }
}
