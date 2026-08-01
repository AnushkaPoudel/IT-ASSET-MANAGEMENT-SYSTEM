package org.app.itassetmanagementsystem.exception;

public class EmployeeNotFoundException  extends RuntimeException {
    public EmployeeNotFoundException(Long id) {

        super("Request not found with id: " + id);
    }
    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
