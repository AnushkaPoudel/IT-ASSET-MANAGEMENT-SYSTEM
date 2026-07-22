package org.app.itassetmanagementsystem.model;

import jakarta.persistence.*;
import lombok.*;
import org.app.itassetmanagementsystem.enums.Priority;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.RequestType;

import java.time.LocalDateTime;

@Entity
@Table(name = "requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Request {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long requestId;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "asset_id")
    private Asset asset;

    @Enumerated(EnumType.STRING)
    private RequestType requestType;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    @Column(length = 500)
    private String reason;

    @Column(length = 500)
    private String managerComments;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

//    private LocalDateTime managerActionDate;
//
//    private Long managerId;

}