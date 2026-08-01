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
public class ManagerDashboardDTO {

    private Long managerId;

    private String managerName;

    private int totalTeamMembers;

    private int pendingApprovalCount;

    private int approvedToday;

    private int rejectedToday;

    private List<PendingApprovalDTO> pendingRequests;

}