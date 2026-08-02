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
public class EmployeeDashboardDTO {

    private Long employeeId;

    private String employeeCode;

    private String employeeName;

    private String department;

    private String designation;

    private int activeAssetCount;

    private int pendingRequestCount;

    private int completedRequestCount;

    private List<ActiveAssignmentDTO> activeAssignments;

    private List<RequestHistoryDTO> recentRequests;
}