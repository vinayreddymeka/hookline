package com.hookline.ingest.tenant;

import java.util.UUID;
import org.springframework.data.repository.Repository;

public interface TenantRepository extends Repository<Tenant, UUID> {

    boolean existsById(UUID id);
}
