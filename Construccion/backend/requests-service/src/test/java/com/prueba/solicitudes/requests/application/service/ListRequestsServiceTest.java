package com.prueba.solicitudes.requests.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.prueba.solicitudes.requests.domain.models.common.PageResult;
import com.prueba.solicitudes.requests.domain.models.request.ListRequestsQuery;
import com.prueba.solicitudes.requests.domain.models.request.MedicationRequest;
import com.prueba.solicitudes.requests.domain.ports.outbound.RequestPersistencePort;

@ExtendWith(MockitoExtension.class)
class ListRequestsServiceTest {

    @Mock
    private RequestPersistencePort requests;

    @InjectMocks
    private ListRequestsService service;

    @Test
    void delegatesToThePortWithTheGivenPage() {
        PageResult<MedicationRequest> page = new PageResult<>(List.of(), 2, 20, 0, 0);
        when(requests.findByUser(5L, 2, 20)).thenReturn(page);

        assertThat(service.list(new ListRequestsQuery(5L, 2, 20))).isSameAs(page);
    }

    @Test
    void normalizesNegativePageAndOutOfRangeSizes() {
        when(requests.findByUser(5L, 0, 10)).thenReturn(new PageResult<>(List.of(), 0, 10, 0, 0));
        when(requests.findByUser(5L, 0, 50)).thenReturn(new PageResult<>(List.of(), 0, 50, 0, 0));

        service.list(new ListRequestsQuery(5L, -3, 0));
        service.list(new ListRequestsQuery(5L, 0, 500));

        verify(requests).findByUser(5L, 0, 10);
        verify(requests).findByUser(5L, 0, 50);
    }
}
