package com.prueba.solicitudes.requests.domain.ports.inbound;

import com.prueba.solicitudes.requests.domain.models.common.PageResult;
import com.prueba.solicitudes.requests.domain.models.request.ListRequestsQuery;
import com.prueba.solicitudes.requests.domain.models.request.MedicationRequest;

public interface ListRequestsUseCase {

    PageResult<MedicationRequest> list(ListRequestsQuery query);
}
