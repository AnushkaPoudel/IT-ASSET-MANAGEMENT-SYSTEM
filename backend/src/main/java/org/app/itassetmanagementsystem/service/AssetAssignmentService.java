package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.request.AssignAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.request.AssignReplacementRequestDTO;
import org.app.itassetmanagementsystem.enums.AssignmentStatus;
import org.app.itassetmanagementsystem.model.AssetAssignment;

import java.util.List;

public interface AssetAssignmentService {

    AssetAssignment assignAsset(AssignAssetRequestDTO assignRequest);

    List<AssetAssignment> getAssignmentsByEmployee(Long employeeId);

    List<AssetAssignment> getActiveAssignments();

    /** All assignments, optionally filtered by status. Null status returns every assignment. */
    List<AssetAssignment> getAssignments(AssignmentStatus status);

    List<AssetAssignment> getAssetHistory(Long assetId);

    AssetAssignment returnAsset(Long requestId);

    AssetAssignment replaceAsset(
            Long requestId,
            AssignReplacementRequestDTO dto);


}