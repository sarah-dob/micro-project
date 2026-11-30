package at.htl.workloads.reservation;

import at.htl.model.reservation.ReservationDTO;
import at.htl.model.reservation.ReservationRequest;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationService {
    ReservationDTO createReservation(ReservationRequest request);
    List<ReservationDTO> getAllReservations();
    ReservationDTO getReservation(Long id);
    ReservationDTO updateReservation(Long id, ReservationRequest request);
    void deleteReservation(Long id);

    List<ReservationDTO> getReservationsByCustomer(Long customerId);
    List<ReservationDTO> getReservationsByTable(Long tableId);
    List<ReservationDTO> getReservationsByStatus(ReservationStatus status);
    List<ReservationDTO> getReservationsBetween(LocalDateTime from, LocalDateTime to);
    List<ReservationDTO> getOverlappingReservations(
            Long tableId, LocalDateTime from, LocalDateTime to);
}
