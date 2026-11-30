package at.htl.model.reservation;

import at.htl.workloads.reservation.ReservationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record ReservationRequest(
        @NotNull LocalDateTime reservedFrom,
        @NotNull LocalDateTime reservedTo,
        @NotNull @Positive Integer partySize,
        @NotNull ReservationStatus status,
        @NotNull Long customerId,
        @NotNull Long tableId
) {}
