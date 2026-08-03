package org.app.itassetmanagementsystem.repository;

import org.app.itassetmanagementsystem.enums.AssignmentStatus;
import org.app.itassetmanagementsystem.model.AssetAssignment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface AssetAssignmentRepository extends JpaRepository<AssetAssignment, Long> {

    List<AssetAssignment> findByEmployeeEmployeeId(Long employeeId);

    List<AssetAssignment> findByStatus(
            AssignmentStatus status);

    List<AssetAssignment> findByAsset_Id(Long assetId);

    Optional<AssetAssignment>
    findByEmployeeEmployeeIdAndStatus(
            Long employeeId,
            AssignmentStatus status);

    Optional<AssetAssignment>
    findByAsset_IdAndStatus(
            Long assetId,
            AssignmentStatus status);

    Optional<AssetAssignment>
    findByRequestRequestIdAndStatus(
            Long requestId,
            AssignmentStatus status);
    Optional<AssetAssignment> findTopByOrderByAssignmentIdDesc();

    Optional<AssetAssignment> findByAsset_IdAndEmployeeEmployeeIdAndStatus(
            Long assetId,
            Long employeeId,
            AssignmentStatus status);


}