package com.hookline.ingest.endpoint;

import com.hookline.domain.EndpointUrl;
import com.hookline.domain.TenantId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "endpoints")
public class Endpoint {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID tenantId;

    private String url;

    private String description;

    private String secret;

    @Enumerated(EnumType.STRING)
    private EndpointStatus status;

    private Instant createdAt;

    protected Endpoint() {
        // JPA needs it
    }

    Endpoint(TenantId tenantId, EndpointUrl url, String description, String secret) {
        this.tenantId = tenantId.value();
        this.url = url.value();
        this.description = description;
        this.secret = secret;
        this.status = EndpointStatus.ACTIVE;
        // Postgres stores microseconds, so the value returned now matches the one read back later
        this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    public UUID getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public String getDescription() {
        return description;
    }

    public String getSecret() {
        return secret;
    }

    public EndpointStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
