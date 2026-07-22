package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.exception.RequestNotFoundException;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service

public class RequestServiceImpl implements RequestService {

    private final RequestRepository requestRepository;

    public RequestServiceImpl(RequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    @Override
    public Request raiseRequest(Request request) {

        request.setStatus(RequestStatus.PENDING);

        request.setCreatedAt(LocalDateTime.now());

        request.setUpdatedAt(LocalDateTime.now());

        return requestRepository.save(request);

    }

    @Override
    public List<Request> getPendingRequests() {

        return requestRepository.findByStatus(RequestStatus.PENDING);

    }

    @Override
    public Request approveRequest(Long requestId, String managerComments) {

        Request request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RequestNotFoundException("Request not found with id : " + requestId));

        request.setStatus(RequestStatus.APPROVED);

        request.setManagerComments(managerComments);

        request.setUpdatedAt(LocalDateTime.now());

        return requestRepository.save(request);

    }

    @Override
    public Request rejectRequest(Long requestId, String managerComments) {

        Request request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RequestNotFoundException("Request not found with id : " + requestId));

        request.setStatus(RequestStatus.REJECTED);

        request.setManagerComments(managerComments);

        request.setUpdatedAt(LocalDateTime.now());

        return requestRepository.save(request);

    }
}