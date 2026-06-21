package com.matheusilvadev.cii.error;

public class AppException extends RuntimeException {
    private final AppError error;

    public AppException(AppError error) {
        super(error.message());
        this.error = error;
    }

    public AppError error() {
        return error;
    }
}
