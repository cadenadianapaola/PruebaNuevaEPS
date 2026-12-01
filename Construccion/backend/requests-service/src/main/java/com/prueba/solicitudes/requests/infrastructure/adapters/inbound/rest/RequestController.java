package com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.prueba.solicitudes.requests.domain.models.request.ListRequestsQuery;
import com.prueba.solicitudes.requests.domain.ports.inbound.CreateRequestUseCase;
import com.prueba.solicitudes.requests.domain.ports.inbound.ListRequestsUseCase;
import com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest.dto.CreateRequestRequest;
import com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest.dto.PageResponse;
import com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest.dto.RequestResponse;
import com.prueba.solicitudes.requests.infrastructure.common.mapper.RequestRestMapper;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/solicitudes")
public class RequestController {

    private final CreateRequestUseCase createRequest;
    private final ListRequestsUseCase listRequests;
    private final RequestRestMapper mapper;

    public RequestController(CreateRequestUseCase createRequest, ListRequestsUseCase listRequests,
            RequestRestMapper mapper) {
        this.createRequest = createRequest;
        this.listRequests = listRequests;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<RequestResponse> create(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateRequestRequest request) {
        RequestResponse response = mapper.toResponse(createRequest.create(mapper.toCommand(userId(jwt), request)));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<PageResponse<RequestResponse>> list(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(mapper.toResponse(listRequests.list(new ListRequestsQuery(userId(jwt), page, size))));
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
