package at.htl.workloads.reservation;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import javax.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class ReservationRepositoryImpl implements ReservationRepository{

    @Inject
    EntityManager entityManager;

    @Override
    public List<Reservation> findAll() {
        return entityManager.createQuery("select r from Reservation r", Reservation.class)
                .getResultList();
    }

    @Override
    public Reservation findById(Long id) {
        return entityManager.find(Reservation.class, id);
    }

    @Override
    @Transactional
    public void add(Reservation reservation) {
        entityManager.persist(reservation);
    }

    @Override
    @Transactional
    public Reservation update(Reservation reservation) {
        return entityManager.merge(reservation);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Reservation reservation = entityManager.find(Reservation.class, id);
        if (reservation != null){
            entityManager.remove(reservation);
        }
    }

    @Override
    public List<Reservation> findByCustomerId(Long customerId) {
        return entityManager
                .createQuery("select r from Reservation r where r.customer.id = :customerId", Reservation.class)
                .setParameter("customerId", customerId)
                .getResultList();
    }

    @Override
    public List<Reservation> findByTableId(Long tableId) {
        return entityManager
                .createQuery("select r from Reservation r where r.table.id = :tableId", Reservation.class)
                .setParameter("tableId", tableId)
                .getResultList();
    }

    @Override
    public List<Reservation> findByStatus(ReservationStatus status) {
        return entityManager
                .createQuery("select r from Reservation r where r.status = :status", Reservation.class)
                .setParameter("status", status)
                .getResultList();
    }

    @Override
    public List<Reservation> findByDateRange(LocalDateTime from, LocalDateTime to) {
        return entityManager
                .createQuery("select r from Reservation r " +
                                "where r.reservedFrom >= :from " +
                                "and r.reservedFrom < :to", Reservation.class)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }

    @Override
    public List<Reservation> findOverlappingReservations(Long tableId, LocalDateTime from, LocalDateTime to) {
        return entityManager
                .createQuery("select r from Reservation r " +
                                "where r.table.id = :tableId " +
                                "and r.status = :status " +
                                "and r.reservedFrom < :to " +
                                "and r.reservedTo > :from", Reservation.class)
                .setParameter("tableId", tableId)
                .setParameter("status", ReservationStatus.CONFIRMED)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }
}
