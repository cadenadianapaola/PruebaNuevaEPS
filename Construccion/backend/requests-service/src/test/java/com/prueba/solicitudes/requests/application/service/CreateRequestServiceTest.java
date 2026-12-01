package com.prueba.solicitudes.requests.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.prueba.solicitudes.requests.domain.exceptions.ErrorCodes;
import com.prueba.solicitudes.requests.domain.exceptions.FieldViolation;
import com.prueba.solicitudes.requests.domain.exceptions.InvalidBusinessRuleException;
import com.prueba.solicitudes.requests.domain.exceptions.ResourceNotFoundException;
import com.prueba.solicitudes.requests.domain.models.medication.Medication;
import com.prueba.solicitudes.requests.domain.models.request.CreateRequestCommand;
import com.prueba.solicitudes.requests.domain.models.request.MedicationRequest;
import com.prueba.solicitudes.requests.domain.ports.outbound.MedicationPersistencePort;
import com.prueba.solicitudes.requests.domain.ports.outbound.RequestPersistencePort;

@ExtendWith(MockitoExtension.class)
class CreateRequestServiceTest {

    private static final Medication POS = new Medication(1L, "Acetaminofén", true);
    private static final Medication NON_POS = new Medication(7L, "Adalimumab", false);

    @Mock
    private MedicationPersistencePort medications;

    @Mock
    private RequestPersistencePort requests;

    @InjectMocks
    private CreateRequestService service;

    @Test
    void createsAPosRequestIgnoringAnyExtraData() {
        when(medications.findActiveById(1L)).thenReturn(Optional.of(POS));
        when(requests.save(any(MedicationRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(new CreateRequestCommand(5L, 1L, "ORD-1", "Calle 1", "3001234567", "a@b.co"));

        ArgumentCaptor<MedicationRequest> saved = ArgumentCaptor.forClass(MedicationRequest.class);
        verify(requests).save(saved.capture());
        assertThat(saved.getValue().nonPos()).isFalse();
        assertThat(saved.getValue().userId()).isEqualTo(5L);
        assertThat(saved.getValue().status()).isEqualTo(MedicationRequest.STATUS_FILED);
        assertThat(saved.getValue().orderNumber()).isNull();
        assertThat(saved.getValue().phone()).isNull();
    }

    @Test
    void createsANonPosRequestWithTrimmedData() {
        when(medications.findActiveById(7L)).thenReturn(Optional.of(NON_POS));
        when(requests.save(any(MedicationRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(new CreateRequestCommand(5L, 7L, " ORD-1 ", " Calle 1 # 2 ", "3001234567", " a@b.co "));

        ArgumentCaptor<MedicationRequest> saved = ArgumentCaptor.forClass(MedicationRequest.class);
        verify(requests).save(saved.capture());
        assertThat(saved.getValue().nonPos()).isTrue();
        assertThat(saved.getValue().orderNumber()).isEqualTo("ORD-1");
        assertThat(saved.getValue().address()).isEqualTo("Calle 1 # 2");
        assertThat(saved.getValue().contactEmail()).isEqualTo("a@b.co");
    }

    @Test
    void reportsEveryMissingFieldOfANonPosRequest() {
        when(medications.findActiveById(7L)).thenReturn(Optional.of(NON_POS));

        assertThatThrownBy(() -> service.create(new CreateRequestCommand(5L, 7L, "  ", null, "", null)))
                .isInstanceOfSatisfying(InvalidBusinessRuleException.class, ex -> {
                    assertThat(ex.getCode()).isEqualTo(ErrorCodes.REQUEST_NON_POS_DATA_REQUIRED);
                    assertThat(ex.getViolations()).containsExactly(
                            new FieldViolation("numeroOrden", ErrorCodes.FIELD_REQUIRED),
                            new FieldViolation("direccion", ErrorCodes.FIELD_REQUIRED),
                            new FieldViolation("telefono", ErrorCodes.FIELD_REQUIRED),
                            new FieldViolation("correoElectronico", ErrorCodes.FIELD_REQUIRED));
                });
        verify(requests, never()).save(any());
    }

    @Test
    void reportsFormatErrorsForPhoneAndEmail() {
        when(medications.findActiveById(7L)).thenReturn(Optional.of(NON_POS));

        assertThatThrownBy(() -> service.create(new CreateRequestCommand(5L, 7L, "ORD-1", "Calle 1", "12ab", "no-mail")))
                .isInstanceOfSatisfying(InvalidBusinessRuleException.class, ex -> assertThat(ex.getViolations())
                        .containsExactlyInAnyOrder(
                                new FieldViolation("telefono", ErrorCodes.FIELD_INVALID_FORMAT),
                                new FieldViolation("correoElectronico", ErrorCodes.FIELD_INVALID_EMAIL)));
    }

    @Test
    void failsWhenTheMedicationDoesNotExistOrIsInactive() {
        when(medications.findActiveById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(new CreateRequestCommand(5L, 99L, null, null, null, null)))
                .isInstanceOf(ResourceNotFoundException.class)
                .extracting("code").isEqualTo(ErrorCodes.MEDICATION_NOT_FOUND);
    }

    @Test
    void keepsTheListOfViolationsUnmodifiable() {
        InvalidBusinessRuleException ex = new InvalidBusinessRuleException("X",
                List.of(new FieldViolation("a", "FIELD_REQUIRED")));

        assertThatThrownBy(() -> ex.getViolations().add(new FieldViolation("b", "c")))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
