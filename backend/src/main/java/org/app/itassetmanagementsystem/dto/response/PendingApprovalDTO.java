package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.app.itassetmanagementsystem.enums.Priority;
import org.app.itassetmanagementsystem.enums.RequestType;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingApprovalDTO {

    private Long requestId;

    private Long employeeId;

    private String employeeCode;

    private String employeeName;

    private String department;

    private Long assetId;

    private String assetCode;

    private String assetName;

    private RequestType requestType;

    private Priority priority;

    private String reason;

    private LocalDateTime requestedAt;

}