package org.app.itassetmanagementsystem.controller;

import jakarta.validation.Valid;
import org.app.itassetmanagementsystem.dto.request.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReturnRequestDTO;
import org.app.itassetmanagementsystem.dto.response.RequestResponseDTO;
import org.app.itassetmanagementsystem.mapper.RequestMapper;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.dto.request.NewAssetRequestDTO;
import org.app.itassetmanagementsystem.service.RequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/requests")
public class RequestController {

    private final RequestService requestService;
    private final RequestMapper requestMapper;


    public RequestController(
            RequestService requestService,
            RequestMapper requestMapper) {

        this.requestService = requestService;
        this.requestMapper = requestMapper;
    }

    // ==========================================================
    // Request Creation
    // ==========================================================
    @PostMapping("/new-asset")
    public ResponseEntity<RequestResponseDTO> raiseNewAssetRequest(
            @Valid @RequestBody NewAssetRequestDTO dto) {

        Request request =
                requestService.raiseNewAssetRequest(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestMapper.toResponseDTO(request));
    }

    @PostMapping("/return")
    public ResponseEntity<RequestResponseDTO> raiseReturnRequest(
            @Valid @RequestBody ReturnRequestDTO dto) {

        Request request = requestService.raiseReturnRequest(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestMapper.toResponseDTO(request));
    }

    @PostMapping("/repair")
    public ResponseEntity<RequestResponseDTO> raiseRepairRequest(
            @Valid @RequestBody RepairRequestDTO dto) {

        Request request = requestService.raiseRepairRequest(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestMapper.toResponseDTO(request));
    }

    @PostMapping("/replacement")
    public ResponseEntity<RequestResponseDTO> raiseReplacementRequest(
            @Valid @RequestBody ReplacementRequestDTO dto) {

        Request request = requestService.raiseReplacementRequest(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestMapper.toResponseDTO(request));
    }

    // ==========================================================
    // Retrieval
    // ==========================================================


    @GetMapping("/{id}")
    public ResponseEntity<RequestResponseDTO> getRequestById(
            @PathVariable Long id) {

        Request request = requestService.getRequestById(id);

        return ResponseEntity.ok(
                requestMapper.toResponseDTO(request));
    }
}