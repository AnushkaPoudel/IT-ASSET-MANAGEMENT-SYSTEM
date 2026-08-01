package org.app.itassetmanagementsystem.exception;

public class EmployeeOperationNotAllowedException
        extends RuntimeException {

    public EmployeeOperationNotAllowedException(String message) {
        super(message);
    }
}