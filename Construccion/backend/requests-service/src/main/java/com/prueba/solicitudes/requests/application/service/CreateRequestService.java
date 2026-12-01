package com.prueba.solicitudes.requests.application.service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prueba.solicitudes.requests.domain.exceptions.ErrorCodes;
import com.prueba.solicitudes.requests.domain.exceptions.FieldViolation;
import com.prueba.solicitudes.requests.domain.exceptions.InvalidBusinessRuleException;
import com.prueba.solicitudes.requests.domain.exceptions.ResourceNotFoundException;
import com.prueba.solicitudes.requests.domain.models.medication.Medication;
import com.prueba.solicitudes.requests.domain.models.request.CreateRequestCommand;
import com.prueba.solicitudes.requests.domain.models.request.MedicationRequest;
import com.prueba.solicitudes.requests.domain.ports.inbound.CreateRequestUseCase;
import com.prueba.solicitudes.requests.domain.ports.outbound.MedicationPersistencePort;
import com.prueba.solicitudes.requests.domain.ports.outbound.RequestPersistencePort;

@Service
public class CreateRequestService implements CreateRequestUseCase {

    // Field names match the JSON keys of the API so clients can map each violation to its input.
    static final String FIELD_ORDER_NUMBER = "numeroOrden";
    static final String FIELD_ADDRESS = "direccion";
    static final String FIELD_PHONE = "telefono";
    static final String FIELD_CONTACT_EMAIL = "correoElectronico";

    private static final int MAX_ORDER_NUMBER = 50;
    private static final int MAX_ADDRESS = 200;
    private static final int MAX_EMAIL = 150;
    private static final Pattern PHONE = Pattern.compile("^[0-9]{7,15}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final MedicationPersistencePort medications;
    private final RequestPersistencePort requests;

    public CreateRequestService(MedicationPersistencePort medications, RequestPersistencePort requests) {
        this.medications = medications;
        this.requests = requests;
    }

    @Override
    @Transactional
    public MedicationRequest create(CreateRequestCommand command) {
        Medication medication = medications.findActiveById(command.medicationId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCodes.MEDICATION_NOT_FOUND));

        boolean nonPos = !medication.pos();
        String orderNumber = null;
        String address = null;
        String phone = null;
        String contactEmail = null;

        if (nonPos) {
            orderNumber = clean(command.orderNumber());
            address = clean(command.address());
            phone = clean(command.phone());
            contactEmail = clean(command.contactEmail());
            assertNonPosData(orderNumber, address, phone, contactEmail);
        }

        return requests.save(new MedicationRequest(null, command.userId(), medication.id(), medication.name(),
                nonPos, orderNumber, address, phone, contactEmail, MedicationRequest.STATUS_FILED, null));
    }

    private void assertNonPosData(String orderNumber, String address, String phone, String contactEmail) {
        List<FieldViolation> violations = new ArrayList<>();
        check(violations, FIELD_ORDER_NUMBER, orderNumber, MAX_ORDER_NUMBER, null, ErrorCodes.FIELD_INVALID_FORMAT);
        check(violations, FIELD_ADDRESS, address, MAX_ADDRESS, null, ErrorCodes.FIELD_INVALID_FORMAT);
        check(violations, FIELD_PHONE, phone, Integer.MAX_VALUE, PHONE, ErrorCodes.FIELD_INVALID_FORMAT);
        check(violations, FIELD_CONTACT_EMAIL, contactEmail, MAX_EMAIL, EMAIL, ErrorCodes.FIELD_INVALID_EMAIL);

        if (!violations.isEmpty()) {
            throw new InvalidBusinessRuleException(ErrorCodes.REQUEST_NON_POS_DATA_REQUIRED, violations);
        }
    }

    private void check(List<FieldViolation> violations, String field, String value, int maxLength, Pattern format,
            String formatCode) {
        if (value == null) {
            violations.add(new FieldViolation(field, ErrorCodes.FIELD_REQUIRED));
        } else if (value.length() > maxLength) {
            violations.add(new FieldViolation(field, ErrorCodes.FIELD_INVALID_SIZE));
        } else if (format != null && !format.matcher(value).matches()) {
            violations.add(new FieldViolation(field, formatCode));
        }
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
