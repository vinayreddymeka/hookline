package com.hookline.domain;

import java.util.Objects;
import java.util.UUID;

public record EndpointId(UUID value) {

    public EndpointId {
        Objects.requireNonNull(value, "EndpointId value must not be null");
    }
}
