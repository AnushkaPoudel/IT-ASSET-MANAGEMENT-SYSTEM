package org.app.itassetmanagementsystem.exception;

public class ActiveAssignmentNotFoundException extends RuntimeException {

    public ActiveAssignmentNotFoundException(Long employeeId) {
        super("No active asset assignment found for employee with id: " + employeeId);
    }
}