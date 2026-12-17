package com.hookline.ingest.endpoint;

import java.time.Instant;
import java.util.UUID;

// The only response with the secret: the tenant sees it once, when the endpoint is created.
record EndpointCreatedResponse(UUID id, String url, String description, EndpointStatus status, Instant createdAt,
        String secret) {

    static EndpointCreatedResponse from(Endpoint endpoint) {
        return new EndpointCreatedResponse(endpoint.getId(), endpoint.getUrl(), endpoint.getDescription(),
                endpoint.getStatus(), endpoint.getCreatedAt(), endpoint.getSecret());
    }
}
