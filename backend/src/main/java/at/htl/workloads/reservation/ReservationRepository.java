package at.htl.workloads.reservation;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository {

    List<Reservation> findAll();

    Reservation findById(Long id);

    void add(Reservation reservation);

    Reservation update(Reservation reservation);

    void deleteById(Long id);

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByTableId(Long tableId);

    List<Reservation> findByStatus(ReservationStatus status);

    List<Reservation> findByDateRange(LocalDateTime from, LocalDateTime to);

    List<Reservation> findOverlappingReservations(Long tableId, LocalDateTime from, LocalDateTime to);
}
