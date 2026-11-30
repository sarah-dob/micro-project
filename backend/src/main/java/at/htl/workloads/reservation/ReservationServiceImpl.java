package at.htl.workloads.reservation;

import at.htl.model.reservation.ReservationDTO;
import at.htl.model.reservation.ReservationRequest;
import at.htl.workloads.customer.Customer;
import at.htl.workloads.customer.CustomerRepositoryImpl;
import at.htl.workloads.restauranttable.RestaurantTable;
import at.htl.workloads.restauranttable.RestaurantTableRepositoryImpl;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
@Transactional
public class ReservationServiceImpl implements ReservationService{

    private final ReservationRepositoryImpl reservationRepository;
    private final CustomerRepositoryImpl customerRepository;
    private final RestaurantTableRepositoryImpl restaurantTableRepository;
    private final ReservationMapper reservationMapper;

    @Inject
    public ReservationServiceImpl(ReservationRepositoryImpl reservationRepository, CustomerRepositoryImpl customerRepository,
                                  RestaurantTableRepositoryImpl restaurantTableRepository, ReservationMapper reservationMapper) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantTableRepository = restaurantTableRepository;
        this.reservationMapper = reservationMapper;
    }

    @Override
    public ReservationDTO createReservation(ReservationRequest request) {
        Customer customer = customerRepository.findById(request.customerId());
        RestaurantTable table = restaurantTableRepository.findById(request.tableId());

        if (customer == null || table == null) {
            throw new IllegalArgumentException("Kunde oder Tisch nicht gefunden");
        }
        validate(request, table, null);

        Reservation reservation = new Reservation();
        reservation.setReservedFrom(request.reservedFrom());
        reservation.setReservedTo(request.reservedTo());
        reservation.setPartySize(request.partySize());
        reservation.setStatus(request.status());
        reservation.setCustomer(customer);
        reservation.setTable(table);

        reservationRepository.add(reservation);
        return reservationMapper.toDto(reservation);
    }

    @Override
    public List<ReservationDTO> getAllReservations() {
        return reservationRepository.findAll()
                .stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public ReservationDTO getReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id);
        return reservation == null ? null : reservationMapper.toDto(reservation);
    }

    @Override
    public ReservationDTO updateReservation(Long id, ReservationRequest request) {
        Reservation reservation = reservationRepository.findById(id);
        if (reservation == null) return null;

        Customer customer = customerRepository.findById(request.customerId());
        RestaurantTable table = restaurantTableRepository.findById(request.tableId());

        if (customer == null || table == null) {
            throw new IllegalArgumentException("Kunde oder Tisch nicht gefunden");
        }
        validate(request, table, id);

        reservation.setReservedFrom(request.reservedFrom());
        reservation.setReservedTo(request.reservedTo());
        reservation.setPartySize(request.partySize());
        reservation.setStatus(request.status());
        reservation.setCustomer(customer);
        reservation.setTable(table);

        reservationRepository.update(reservation);
        return reservationMapper.toDto(reservation);
    }

    @Override
    public void deleteReservation(Long id) {
        reservationRepository.deleteById(id);
    }

    @Override
    public List<ReservationDTO> getReservationsByCustomer(Long customerId) {

        return reservationRepository.findByCustomerId(customerId)
                .stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public List<ReservationDTO> getReservationsByTable(Long tableId) {
        return reservationRepository.findByTableId(tableId)
                .stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public List<ReservationDTO> getReservationsByStatus(ReservationStatus status) {
        return reservationRepository.findByStatus(status)
                .stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public List<ReservationDTO> getReservationsBetween(LocalDateTime from, LocalDateTime to) {
            return reservationRepository.findByDateRange(from, to)
                    .stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public List<ReservationDTO> getOverlappingReservations(Long tableId, LocalDateTime from, LocalDateTime to) {
        return reservationRepository.findOverlappingReservations(tableId, from, to)
                .stream().map(reservationMapper::toDto).toList();
    }

    /**
     * Checks the time window, the table size and double bookings.
     * Only confirmed reservations block a table; ownId is skipped so an update does not clash with itself.
     */
    private void validate(ReservationRequest request, RestaurantTable table, Long ownId) {
        if (!request.reservedTo().isAfter(request.reservedFrom())) {
            throw new IllegalArgumentException("Das Ende muss nach dem Beginn liegen");
        }
        if (request.partySize() > table.getSeats()) {
            throw new IllegalArgumentException(
                    "Tisch " + table.getTableNumber() + " hat nur " + table.getSeats() + " Plätze");
        }
        if (request.status() != ReservationStatus.CONFIRMED) {
            return;
        }
        boolean clash = reservationRepository
                .findOverlappingReservations(table.getId(), request.reservedFrom(), request.reservedTo())
                .stream()
                .anyMatch(r -> !r.getId().equals(ownId));
        if (clash) {
            throw new IllegalArgumentException(
                    "Tisch " + table.getTableNumber() + " ist in diesem Zeitraum schon reserviert");
        }
    }
}
