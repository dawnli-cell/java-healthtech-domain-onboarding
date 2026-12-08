package com.example.healthnotify;

import java.util.Map;

public final class DomainOnboarding {
    private final InfraiClient client;

    public DomainOnboarding(InfraiClient client) { this.client = client; }

    public String prepare(String domain) {
        String zone = client.request("POST", "/dns/domain/add", "{\"domain\":\"" + domain + "\"}", Map.of());
        String zoneId = value(zone, "zone_id");
        client.request("PUT", "/dns/record/upsert", "{\"zone_id\":\"" + zoneId + "\",\"record_type\":\"TXT\",\"name\":\"@\",\"content\":\"v=spf1 include:infrai.cc ~all\"}", Map.of());
        client.request("PUT", "/dns/record/upsert", "{\"zone_id\":\"" + zoneId + "\",\"record_type\":\"CNAME\",\"name\":\"selector._domainkey\",\"content\":\"selector.dkim.infrai.cc\"}", Map.of());
        client.request("PUT", "/dns/record/upsert", "{\"zone_id\":\"" + zoneId + "\",\"record_type\":\"TXT\",\"name\":\"_dmarc\",\"content\":\"v=DMARC1; p=quarantine\"}", Map.of());
        String verification = client.request("POST", "/email/domain/verify", "{\"domain\":\"" + domain + "\"}", Map.of());
        client.request("POST", "/email/domain/rotate_dkim/" + domain, "{}", Map.of());
        return value(verification, "status");
    }

    private static String value(String json, String key) {
        String marker = "\"" + key + "\":";
        int start = json.indexOf(marker) + marker.length();
        if (start <= marker.length() - 1) throw new IllegalStateException("missing " + key);
        int quote = json.indexOf('"', start);
        int end = json.indexOf('"', quote + 1);
        return json.substring(quote + 1, end);
    }
}
