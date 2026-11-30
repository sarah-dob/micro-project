package at.htl.model.reservation;

import at.htl.workloads.reservation.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationRequest(
        LocalDateTime reservedFrom,
        LocalDateTime reservedTo,
        Integer partySize,
        ReservationStatus status,
        Long customerId,
        Long tableId
) {}
