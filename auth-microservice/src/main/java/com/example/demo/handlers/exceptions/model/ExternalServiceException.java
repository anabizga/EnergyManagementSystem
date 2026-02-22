package com.example.demo.handlers.exceptions.model;

import org.springframework.http.HttpStatus;
import java.util.List;

public class ExternalServiceException extends CustomException {
    public ExternalServiceException(String serviceName, HttpStatus status, String message, List<String> details) {
        super(
                serviceName,
                status,
                message,
                details
        );
    }
}
