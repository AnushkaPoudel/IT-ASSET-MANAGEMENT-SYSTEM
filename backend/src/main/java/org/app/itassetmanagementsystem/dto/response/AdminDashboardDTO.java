package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardDTO {

    private long totalEmployees;

    private long totalManagers;

    private long totalAssets;

    private long availableAssets;

    private long assignedAssets;

    private long damagedAssets;

    private long underRepairAssets;

    private long pendingManagerRequests;

    private long pendingAdminRequests;

    private long activeAssignments;

    private List<WarrantyReportDTO> warrantyReport;

    private List<DamagedAssetDTO> damagedAssetsList;
}