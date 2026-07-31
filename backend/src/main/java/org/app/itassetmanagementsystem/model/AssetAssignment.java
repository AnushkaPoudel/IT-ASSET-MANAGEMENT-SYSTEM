package org.app.itassetmanagementsystem.model;

import jakarta.persistence.*;
import lombok.*;
import org.app.itassetmanagementsystem.enums.AssignmentStatus;

import java.time.LocalDate;

@Entity
@Table(name = "asset_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long assignmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    private Request request;

    private LocalDate assignedDate;

    private LocalDate expectedReturnDate;

    private LocalDate returnedDate;

    @Enumerated(EnumType.STRING)
    private AssignmentStatus status;

    private String assignedBy;

    @Column(length = 500)
    private String comments;

}