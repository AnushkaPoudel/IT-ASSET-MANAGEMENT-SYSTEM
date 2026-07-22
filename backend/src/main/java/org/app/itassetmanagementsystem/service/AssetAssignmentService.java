package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.AssignAssetRequest;
import org.app.itassetmanagementsystem.model.AssetAssignment;

import java.util.List;

public interface AssetAssignmentService {

    AssetAssignment assignAsset(AssignAssetRequest request);

    List<AssetAssignment> getAssignmentsByEmployee(Long employeeId);

    List<AssetAssignment> getActiveAssignments();

    List<AssetAssignment> getAssetHistory(Long assetId);

}