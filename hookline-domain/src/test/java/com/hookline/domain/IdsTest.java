package com.hookline.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class IdsTest {

    @Test
    void idsWithTheSameValueAreEqual() {
        UUID value = UUID.randomUUID();

        assertEquals(new TenantId(value), new TenantId(value));
    }

    @Test
    void idsRejectNull() {
        assertThrows(NullPointerException.class, () -> new TenantId(null));
        assertThrows(NullPointerException.class, () -> new EndpointId(null));
        assertThrows(NullPointerException.class, () -> new EventId(null));
    }
}
