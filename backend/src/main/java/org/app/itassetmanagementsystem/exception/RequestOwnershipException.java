package org.app.itassetmanagementsystem.exception;

public class RequestOwnershipException extends RuntimeException {

    public RequestOwnershipException(Long requestId) {
        super("Request " + requestId + " does not belong to this manager.");
    }
}