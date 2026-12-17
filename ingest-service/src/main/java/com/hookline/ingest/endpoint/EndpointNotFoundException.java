package com.hookline.ingest.endpoint;

import com.hookline.domain.EndpointId;

public class EndpointNotFoundException extends RuntimeException {

    EndpointNotFoundException(EndpointId id) {
        super("No endpoint with id " + id.value());
    }
}
