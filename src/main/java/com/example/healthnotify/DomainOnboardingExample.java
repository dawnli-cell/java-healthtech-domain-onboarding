package com.example.healthnotify;

public final class DomainOnboardingExample {
    public static void main(String[] args) {
        String to = System.getenv("DEMO_EMAIL_TO");
        if (to == null || to.isBlank()) throw new IllegalStateException("DEMO_EMAIL_TO is required");
        String domain = System.getenv("DEMO_DOMAIN");
        if (domain == null || domain.isBlank()) throw new IllegalStateException("DEMO_DOMAIN is required");
        InfraiClient client = new InfraiClient(AppConfig.fromEnvironment());
        System.out.println("domain verification: " + new DomainOnboarding(client).prepare(domain));
        AppointmentNotification appointment = new AppointmentNotification(to, "Dr. Rao", "2026-11-03T09:00:00Z", true);
        if (appointment.decision() == AppointmentNotification.Decision.SEND) {
            String response = client.emailSend(to, "Appointment reminder", "Your appointment with " + appointment.clinician() + " starts at " + appointment.startsAt() + ".");
            System.out.println("message response: " + response);
        }
    }
}
