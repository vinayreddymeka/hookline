package com.hookline.ingest.endpoint;

import com.hookline.domain.EndpointId;
import com.hookline.domain.TenantId;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/endpoints")
class EndpointController {

    // Anyone can send this header. It's replaced by the login token when security is added.
    private static final String TENANT_HEADER = "X-Tenant-Id";

    private final EndpointService service;

    EndpointController(EndpointService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<EndpointCreatedResponse> create(@RequestHeader(TENANT_HEADER) UUID tenantId,
            @Valid @RequestBody CreateEndpointRequest request) {
        Endpoint endpoint = service.create(new TenantId(tenantId), request.url(), request.description());
        return ResponseEntity.created(URI.create("/v1/endpoints/" + endpoint.getId()))
                .body(EndpointCreatedResponse.from(endpoint));
    }

    @GetMapping
    PagedModel<EndpointResponse> list(@RequestHeader(TENANT_HEADER) UUID tenantId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(service.list(new TenantId(tenantId), pageable).map(EndpointResponse::from));
    }

    @GetMapping("/{id}")
    EndpointResponse get(@RequestHeader(TENANT_HEADER) UUID tenantId, @PathVariable UUID id) {
        return EndpointResponse.from(service.get(new TenantId(tenantId), new EndpointId(id)));
    }
}
