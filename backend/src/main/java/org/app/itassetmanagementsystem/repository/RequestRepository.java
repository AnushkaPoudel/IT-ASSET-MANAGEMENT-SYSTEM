package org.app.itassetmanagementsystem.repository;

import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.model.Request;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {

    // ==========================================================
    // Employee Requests
    // ==========================================================

    List<Request> findByEmployeeEmployeeId(Long employeeId);

    // ==========================================================
    // Request Status
    // ==========================================================

    List<Request> findByStatus(RequestStatus status);

    // ==========================================================
    // Manager Dashboard
    // ==========================================================

    /**
     * Returns pending requests of employees
     * reporting to the given manager.
     */
    List<Request> findByEmployeeManagerEmployeeIdAndStatus(
            Long managerId,
            RequestStatus status);

    /**
     * Returns all requests raised by employees
     * under a manager.
     */
    List<Request> findByEmployeeManagerEmployeeId(
            Long managerId);

    /**
     * Returns today's requests for a manager's team.
     */
    List<Request> findByEmployeeManagerEmployeeIdAndUpdatedAtBetween(
            Long managerId,
            LocalDateTime start,
            LocalDateTime end);

    /**
     * Returns a request only if it belongs to the specified manager's team.
     */
    Optional<Request> findByRequestIdAndEmployeeManagerEmployeeId(
            Long requestId,
            Long managerId);

    Optional<Request> findTopByOrderByRequestIdDesc();

    boolean existsByAsset_IdAndStatusIn(
            Long assetId,
            List<RequestStatus> statuses);

    long countByStatus(RequestStatus status);

    long countByEmployeeEmployeeIdAndStatus(
            Long employeeId,
            RequestStatus status);

}