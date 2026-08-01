package org.app.itassetmanagementsystem.exception;

public class ActiveAssignmentNotFoundException extends RuntimeException {

    public ActiveAssignmentNotFoundException(Long assetId) {
        super("No active assignment found for asset with id: " + assetId);
    }
}