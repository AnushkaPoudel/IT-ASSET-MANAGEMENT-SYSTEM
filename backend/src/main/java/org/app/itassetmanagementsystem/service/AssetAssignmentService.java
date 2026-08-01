package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.request.AssignAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.request.AssignReplacementRequestDTO;
import org.app.itassetmanagementsystem.model.AssetAssignment;

import java.util.List;

public interface AssetAssignmentService {

    AssetAssignment assignAsset(AssignAssetRequestDTO assignRequest);

    List<AssetAssignment> getAssignmentsByEmployee(Long employeeId);

    List<AssetAssignment> getActiveAssignments();

    List<AssetAssignment> getAssetHistory(Long assetId);

    AssetAssignment returnAsset(Long assignmentId);

    AssetAssignment replaceAsset(
            Long requestId,
            AssignReplacementRequestDTO dto);
}