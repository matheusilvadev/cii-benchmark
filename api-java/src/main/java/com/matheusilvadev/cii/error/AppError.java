package com.matheusilvadev.cii.error;

import io.javalin.http.HttpStatus;

public enum AppError {
    MISSING_AUTHORIZATION("Missing Authorization Headers", HttpStatus.BAD_REQUEST),
    INVALID_CREDENTIALS("Invalid Credentials", HttpStatus.UNAUTHORIZED),
    ASSET_DOES_NOT_EXIST("Asset does not exist", HttpStatus.NOT_FOUND),
    ASSET_NAME_TAKEN("This asset name is already registered", HttpStatus.BAD_REQUEST),
    USER_DOES_NOT_EXIST("User does not exist", HttpStatus.NOT_FOUND),
    USERNAME_TAKEN("This username is already registered", HttpStatus.BAD_REQUEST),
    INTERNAL_SERVER_ERROR("Internal Server Error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String message;
    private final HttpStatus status;

    AppError(String message, HttpStatus status) {
        this.message = message;
        this.status = status;
    }

    public String message() {
        return message;
    }

    public HttpStatus status() {
        return status;
    }
}
