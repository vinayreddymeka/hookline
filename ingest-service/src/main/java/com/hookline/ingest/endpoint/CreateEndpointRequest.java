package com.hookline.ingest.endpoint;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record CreateEndpointRequest(
        @NotBlank @Size(max = 2048) String url,
        @Size(max = 500) String description) {
}
