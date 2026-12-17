package com.hookline.domain;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

public record EndpointUrl(String value) {

    public EndpointUrl {
        if (value == null) {
            throw new IllegalArgumentException("URL is required");
        }

        URI uri = parse(value);
        if (uri.getScheme() == null || uri.getHost() == null) {
            throw new IllegalArgumentException("URL must have a scheme and a host");
        }
        if (uri.getRawUserInfo() != null) {
            throw new IllegalArgumentException("URL must not contain a username or password");
        }

        String scheme = uri.getScheme().toLowerCase(Locale.ROOT);
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        if (!isAllowed(scheme, host)) {
            throw new IllegalArgumentException("URL must use https");
        }

        // Only the scheme and host ignore case. The path and query stay as they were.
        String port = uri.getPort() == -1 ? "" : ":" + uri.getPort();
        String query = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery();
        value = scheme + "://" + host + port + uri.getRawPath() + query;
    }

    private static URI parse(String value) {
        try {
            return new URI(value);
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("URL is not valid", e);
        }
    }

    private static boolean isAllowed(String scheme, String host) {
        boolean thisMachine = host.equals("localhost") || host.equals("127.0.0.1");
        return scheme.equals("https") || (scheme.equals("http") && thisMachine);
    }
}
