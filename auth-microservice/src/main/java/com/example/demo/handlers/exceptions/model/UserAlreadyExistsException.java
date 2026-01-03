package com.example.demo.handlers.exceptions.model;

import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

public class UserAlreadyExistsException extends CustomException{
    private static final String MESSAGE = "User already exists";
    private static final HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

    public UserAlreadyExistsException(String resource) {
        super(MESSAGE,httpStatus, resource, new ArrayList<>());
    }
}
