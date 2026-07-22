package org.app.itassetmanagementsystem.controller;

import org.app.itassetmanagementsystem.dto.ManagerActionRequest;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.service.RequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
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

}