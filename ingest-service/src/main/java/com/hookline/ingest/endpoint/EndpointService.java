package com.hookline.ingest.endpoint;

import com.hookline.domain.EndpointId;
import com.hookline.domain.EndpointUrl;
import com.hookline.domain.TenantId;
import com.hookline.ingest.tenant.TenantRepository;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class EndpointService {

    private static final int SECRET_BYTES = 24;
    // A fixed list, so nobody can sort by the secret and learn something about it
    private static final Set<String> SORTABLE = Set.of("createdAt", "url", "status");

    private final EndpointRepository endpoints;
    private final TenantRepository tenants;
    private final SecureRandom random = new SecureRandom();

    EndpointService(EndpointRepository endpoints, TenantRepository tenants) {
        this.endpoints = endpoints;
        this.tenants = tenants;
    }

    @Transactional
    Endpoint create(TenantId tenantId, String url, String description) {
        if (!tenants.existsById(tenantId.value())) {
            throw new InvalidEndpointRequestException("Unknown tenant " + tenantId.value());
        }
        return endpoints.save(new Endpoint(tenantId, parseUrl(url), description, newSecret()));
    }

    @Transactional(readOnly = true)
    Endpoint get(TenantId tenantId, EndpointId id) {
        return endpoints.findByIdAndTenantId(id.value(), tenantId.value())
                .orElseThrow(() -> new EndpointNotFoundException(id));
    }

    @Transactional(readOnly = true)
    Page<Endpoint> list(TenantId tenantId, Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new InvalidEndpointRequestException("Cannot sort by " + order.getProperty());
            }
        });
        return endpoints.findByTenantId(tenantId.value(), pageable);
    }

    private EndpointUrl parseUrl(String url) {
        try {
            return new EndpointUrl(url);
        } catch (IllegalArgumentException e) {
            throw new InvalidEndpointRequestException(e.getMessage(), e);
        }
    }

    private String newSecret() {
        byte[] bytes = new byte[SECRET_BYTES];
        random.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
