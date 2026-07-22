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

    private Long requestId;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    private Long assetId;

    private LocalDate assignedDate;

    private LocalDate expectedReturnDate;

    private LocalDate returnedDate;

    @Enumerated(EnumType.STRING)
    private AssignmentStatus status;

    private String assignedBy;

    private String comments;

}