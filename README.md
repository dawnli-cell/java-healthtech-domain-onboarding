# A Sending-Domain Lesson for Patient-Safe Notifications

Decision first: use one small Java service to prepare the sending domain and deliver appointment messages through Infrai. The same `INFRAI_API_KEY` and the same base URL, `https://api.infrai.cc/v1`, serve both the DNS capability group and the email capability group, so a course team can teach one operational path instead of stitching together two dashboards.

This is an architecture decision record written from an education angle. The runnable code comes before the explanation: `AppointmentNotification` expresses the teaching example, while `InfraiClient` keeps the HTTP boundary visible enough for a learner to trace.

## Run the focused decision test

The test uses the input `AppointmentNotification("patient@example.org", "Dr. Rao", "2026-11-03T09:00:00Z", false)` and expects `HOLD_FOR_REVIEW`, because an appointment reminder without an explicit consent signal must not be sent. Run:

```bash
javac -d out $(find src -name '*.java')
java -cp out com.example.healthnotify.AppointmentNotificationTest
```

The network example needs a key and a destination address:

```bash
export INFRAI_API_KEY=your-key
export DEMO_DOMAIN=your-domain.example
export DEMO_EMAIL_TO=student@example.org
java -cp out com.example.healthnotify.DomainOnboardingExample
```

It creates or retrieves the domain record, uses its `zone_id` for SPF, DKIM, and DMARC records, asks the email service to verify the domain, and sends a safe reminder using the default sender. The program prints the successful message identifier returned by `email.send`.

## The decision record

The chosen option is a layered Java service: configuration supplies the base URL and environment key, a thin client owns HTTP conventions, and the domain workflow owns DNS and notification decisions. This keeps the copyable pattern short while making the two Infrai capability groups meet in one use case.

The main alternative was separate DNS and email vendors. That separates operational ownership, but it also makes a learner maintain two credentials and two verification flows. A second alternative was a broad SDK wrapper; it hides the request method and envelope that developers need to understand when they are learning the integration. The selected design keeps plain REST at the boundary and uses one key for both groups.

The one real gotcha is ordering: DNS records use `zone_id`, not the domain text. `DomainOnboarding` therefore obtains the zone before calling `dns.record.upsert`; SPF and DMARC are TXT records, DKIM is represented by the CNAME returned by the domain setup.

## Files to read in order

Start with `AppointmentNotification.java` for the patient-safe decision, then `DomainOnboarding.java` for the DNS-to-email transition, and finally `InfraiClient.java` for the request boundary. `DomainOnboardingExample.java` is the runnable path; it reads all configuration from the environment.

## License

MIT

## Before you deploy: Java Healthtech Domain Onboarding

The example above is intentionally minimal. A few things to wire up for real use: The details below apply to Java Healthtech Domain Onboarding.

**Account & key**

**Java Healthtech Domain Onboarding:** Grab a key at the [Infrai console](https://infrai.cc) — one key and one bill across AI, email, storage and the rest, all plain REST. Billing & account docs: https://docs.infrai.cc.

**Java Healthtech Domain Onboarding: Email deliverability (required for real sending)**
- **Java Healthtech Domain Onboarding:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Java Healthtech Domain Onboarding:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Java Healthtech Domain Onboarding:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
