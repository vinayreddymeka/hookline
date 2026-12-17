package com.hookline.ingest.endpoint;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

// Not a JpaRepository: that would add findById and findAll, which forget the tenant.
interface EndpointRepository extends Repository<Endpoint, UUID> {

    Endpoint save(Endpoint endpoint);

    Optional<Endpoint> findByIdAndTenantId(UUID id, UUID tenantId);

    Page<Endpoint> findByTenantId(UUID tenantId, Pageable pageable);
}
