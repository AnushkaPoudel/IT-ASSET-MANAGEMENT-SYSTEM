package org.app.itassetmanagementsystem.exception;

public class AssetAssignmentNotFoundException extends RuntimeException {

    public AssetAssignmentNotFoundException(Long id) {
        super("Asset assignment not found with id: " + id);
    }
}