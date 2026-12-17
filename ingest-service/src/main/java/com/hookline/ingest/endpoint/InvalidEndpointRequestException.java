package com.hookline.ingest.endpoint;

public class InvalidEndpointRequestException extends RuntimeException {

    InvalidEndpointRequestException(String message) {
        super(message);
    }

    InvalidEndpointRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
