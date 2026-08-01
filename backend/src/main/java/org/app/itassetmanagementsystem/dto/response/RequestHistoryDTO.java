package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.app.itassetmanagementsystem.enums.Priority;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.RequestType;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class RequestHistoryDTO {

    private Long requestId;

    private RequestType requestType;

    private String assetCode;

    private Priority priority;

    private RequestStatus status;

    private String reason;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}