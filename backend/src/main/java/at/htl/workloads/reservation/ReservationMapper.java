package at.htl.workloads.reservation;

import at.htl.model.reservation.ReservationDTO;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ReservationMapper {
    public ReservationDTO toDto(Reservation reservation) {
        if (reservation == null) return null;

        return new ReservationDTO(
                reservation.getId(),
                reservation.getReservedFrom(),
                reservation.getReservedTo(),
                reservation.getPartySize(),
                reservation.getStatus(),
                reservation.getCustomer() != null
                        ? reservation.getCustomer().getId()
                        : null,
                reservation.getTable() != null
                        ? reservation.getTable().getId()
                        : null
        );
    }

    public void updateEntity(
            Reservation reservation,
            ReservationDTO dto) {

        reservation.setReservedFrom(dto.reservedFrom());
        reservation.setReservedTo(dto.reservedTo());
        reservation.setPartySize(dto.partySize());
        reservation.setStatus(dto.status());
    }
}
