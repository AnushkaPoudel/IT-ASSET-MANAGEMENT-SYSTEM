package org.app.itassetmanagementsystem.controller;
import org.app.itassetmanagementsystem.dto.AssignAssetRequest;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.service.AssetAssignmentService;
import org.app.itassetmanagementsystem.dto.AssignAssetRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/assignments")
public class AssetAssignmentController {

    private final AssetAssignmentService assetAssignmentService;

    public AssetAssignmentController(
            AssetAssignmentService assetAssignmentService) {

        this.assetAssignmentService = assetAssignmentService;
    }

    @PostMapping
    public ResponseEntity<AssetAssignment> assignAsset(
            @RequestBody AssignAssetRequest request){

        return new ResponseEntity<>(

                assetAssignmentService.assignAsset(request),

                HttpStatus.CREATED);

    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<AssetAssignment>>
    getAssignmentsByEmployee(
            @PathVariable Long employeeId){

        return ResponseEntity.ok(

                assetAssignmentService
                        .getAssignmentsByEmployee(employeeId));

    }

    @GetMapping("/active")
    public ResponseEntity<List<AssetAssignment>>
    getActiveAssignments(){

        return ResponseEntity.ok(

                assetAssignmentService
                        .getActiveAssignments());

    }

    @GetMapping("/history/{assetId}")
    public ResponseEntity<List<AssetAssignment>>
    getAssetHistory(
            @PathVariable Long assetId){

        return ResponseEntity.ok(

                assetAssignmentService
                        .getAssetHistory(assetId));

    }
    @PutMapping("/{assignmentId}/return")
    public ResponseEntity<AssetAssignment> returnAsset(
            @PathVariable Long assignmentId) {

        AssetAssignment assignment =
                assetAssignmentService.returnAsset(assignmentId);

        return ResponseEntity.ok(assignment);
    }

}