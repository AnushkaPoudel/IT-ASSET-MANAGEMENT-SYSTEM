package org.app.itassetmanagementsystem.controller;

import jakarta.validation.Valid;
import org.app.itassetmanagementsystem.dto.ManagerActionRequest;
import org.app.itassetmanagementsystem.dto.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.ReturnRequestDTO;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.service.RequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.app.itassetmanagementsystem.dto.ReplacementRequestDTO;
import java.util.List;
import org.app.itassetmanagementsystem.service.AssetAssignmentService;

@RestController
@RequestMapping("/requests")
public class RequestController {

    private final RequestService requestService;
    private final AssetAssignmentService assetAssignmentService;
    public RequestController(
            RequestService requestService,
            AssetAssignmentService assetAssignmentService) {

        this.requestService = requestService;
        this.assetAssignmentService = assetAssignmentService;
    }

    @PostMapping
    public ResponseEntity<Request> raiseRequest(@RequestBody Request request){

        Request savedRequest =
                requestService.raiseRequest(request);

        return new ResponseEntity<>(
                savedRequest,
                HttpStatus.CREATED);

    }
    @GetMapping("/pending")
    public ResponseEntity<List<Request>> getPendingRequests(){

        return ResponseEntity.ok(
                requestService.getPendingRequests());

    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<Request> approveRequest(
            @PathVariable Long id,
            @RequestBody ManagerActionRequest request){

        return ResponseEntity.ok(

                requestService.approveRequest(
                        id,
                        request.getManagerComments()));

    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<Request> rejectRequest(
            @PathVariable Long id,
            @RequestBody ManagerActionRequest request){

        return ResponseEntity.ok(

                requestService.rejectRequest(
                        id,
                        request.getManagerComments()));

    }
    @PutMapping("/{requestId}/return/approve")
    public ResponseEntity<Request> approveReturnRequest(
            @PathVariable Long requestId) {

        return ResponseEntity.ok(
                requestService.approveReturnRequest(requestId)
        );
    }
    @PostMapping("/return")
    public ResponseEntity<Request> raiseReturnRequest(
            @RequestBody ReturnRequestDTO dto) {

        return ResponseEntity.ok(
                requestService.raiseReturnRequest(dto)
        );
    }
    @PostMapping("/repair")
    public ResponseEntity<Request> raiseRepairRequest(
            @Valid @RequestBody RepairRequestDTO dto) {

        return ResponseEntity.ok(
                requestService.raiseRepairRequest(dto)
        );
    }
    @GetMapping("/{id}")
    public ResponseEntity<Request> getRequestById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                requestService.getRequestById(id)
        );

    }
    @PostMapping("/replacement")
    public ResponseEntity<Request> raiseReplacementRequest(
            @Valid @RequestBody ReplacementRequestDTO dto) {

        return ResponseEntity.ok(
                requestService.raiseReplacementRequest(dto)
        );
    }
    @PutMapping("/replace/{requestId}/{replacementAssetId}")
    public ResponseEntity<AssetAssignment> replaceAsset(
            @PathVariable Long requestId,
            @PathVariable Long replacementAssetId,
            @RequestParam String assignedBy,
            @RequestParam String comments) {

        return ResponseEntity.ok(
                assetAssignmentService.replaceAsset(
                        requestId,
                        replacementAssetId,
                        assignedBy,
                        comments
                )
        );
    }
}