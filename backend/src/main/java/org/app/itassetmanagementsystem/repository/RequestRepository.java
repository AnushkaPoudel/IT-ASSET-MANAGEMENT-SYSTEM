package org.app.itassetmanagementsystem.repository;

import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.model.Request;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {
    List<Request> findByStatus(RequestStatus status);

    List<Request> findByEmployeeEmployeeId(Long employeeId);

}