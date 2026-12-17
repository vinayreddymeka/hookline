package com.hookline.ingest.endpoint;

import java.time.Instant;
import java.util.UUID;

record EndpointResponse(UUID id, String url, String description, EndpointStatus status, Instant createdAt) {

    static EndpointResponse from(Endpoint endpoint) {
        return new EndpointResponse(endpoint.getId(), endpoint.getUrl(), endpoint.getDescription(),
                endpoint.getStatus(), endpoint.getCreatedAt());
    }
}
