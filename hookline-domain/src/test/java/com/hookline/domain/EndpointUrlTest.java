package com.hookline.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class EndpointUrlTest {

    @Test
    void twoSpellingsOfOneUrlAreEqual() {
        EndpointUrl upper = new EndpointUrl("HTTPS://A.com/x");
        EndpointUrl lower = new EndpointUrl("https://a.com/x");

        assertEquals(lower, upper);
        assertEquals(lower.hashCode(), upper.hashCode());
    }

    @Test
    void twoSpellingsOfOneUrlAreOneEntryInAHashSet() {
        Set<EndpointUrl> urls = new HashSet<>();
        urls.add(new EndpointUrl("HTTPS://A.com/x"));
        urls.add(new EndpointUrl("https://a.com/x"));

        assertEquals(1, urls.size());
    }

    @Test
    void keepsPortPathAndQueryAsTheyWere() {
        assertEquals("https://a.com:8443/Hooks/In?Key=Ab%20C",
                new EndpointUrl("HTTPS://A.com:8443/Hooks/In?Key=Ab%20C").value());
    }

    @ParameterizedTest
    @ValueSource(strings = {"http://localhost:8089/hook", "http://127.0.0.1:8089/hook"})
    void allowsPlainHttpOnThisMachine(String url) {
        assertEquals(url, new EndpointUrl(url).value());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "ftp://example.com/x",
            "http://example.com",
            "http://localhost.evil.com/x",
            "example.com/x",
            "https:///x",
            "https://a.com/not a url"
    })
    void rejectsAnythingElse(String url) {
        assertThrows(IllegalArgumentException.class, () -> new EndpointUrl(url));
    }
}
