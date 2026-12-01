package com.prueba.solicitudes.requests.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prueba.solicitudes.requests.domain.models.common.PageResult;
import com.prueba.solicitudes.requests.domain.models.request.ListRequestsQuery;
import com.prueba.solicitudes.requests.domain.models.request.MedicationRequest;
import com.prueba.solicitudes.requests.domain.ports.inbound.ListRequestsUseCase;
import com.prueba.solicitudes.requests.domain.ports.outbound.RequestPersistencePort;

@Service
public class ListRequestsService implements ListRequestsUseCase {

    static final int DEFAULT_PAGE_SIZE = 10;
    static final int MAX_PAGE_SIZE = 50;

    private final RequestPersistencePort requests;

    public ListRequestsService(RequestPersistencePort requests) {
        this.requests = requests;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<MedicationRequest> list(ListRequestsQuery query) {
        int page = Math.max(0, query.page());
        int size = query.size() < 1 ? DEFAULT_PAGE_SIZE : Math.min(query.size(), MAX_PAGE_SIZE);
        return requests.findByUser(query.userId(), page, size);
    }
}
