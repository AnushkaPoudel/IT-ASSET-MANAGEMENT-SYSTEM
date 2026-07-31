package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class RequestHistoryDTO {

    private Long requestId;

    private String requestType;

    private String assetCode;

    private String priority;

    private String status;

    private String reason;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}