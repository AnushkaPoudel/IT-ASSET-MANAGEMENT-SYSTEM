package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.response.*;

import java.util.List;

public interface HistoryService {

    List<EmployeeAssetHistoryDTO> getEmployeeAssetHistory();

    List<AssetAllocationHistoryDTO> getAssetAllocationHistory(Long assetId);

    List<RequestHistoryDTO> getRequestHistory();

    List<ActiveAssignmentDTO> getActiveAssignments();

    List<WarrantyReportDTO> getWarrantyReport();

    List<DamagedAssetDTO> getDamagedAssets();
}