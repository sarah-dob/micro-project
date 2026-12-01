package at.htl.api;

import at.htl.model.reservation.ReservationDTO;
import at.htl.model.reservation.ReservationRequest;
import at.htl.workloads.reservation.ReservationService;
import at.htl.workloads.reservation.ReservationStatus;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;
import java.util.List;

@Path("/reservations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservationResource {

    @Inject
    ReservationService reservationService;

    @GET
    public List<ReservationDTO> getAll(@QueryParam("customerId") Long customerId,
                                       @QueryParam("tableId") Long tableId,
                                       @QueryParam("status") ReservationStatus status,
                                       @QueryParam("from") LocalDateTime from,
                                       @QueryParam("to") LocalDateTime to) {
        if (customerId != null) return reservationService.getReservationsByCustomer(customerId);
        if (tableId != null) return reservationService.getReservationsByTable(tableId);
        if (status != null) return reservationService.getReservationsByStatus(status);
        if (from != null && to != null) return reservationService.getReservationsBetween(from, to);
        return reservationService.getAllReservations();
    }

    @GET
    @Path("/overlapping")
    public List<ReservationDTO> getOverlapping(@QueryParam("tableId") Long tableId,
                                               @QueryParam("from") LocalDateTime from,
                                               @QueryParam("to") LocalDateTime to) {
        return reservationService.getOverlappingReservations(tableId, from, to);
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        ReservationDTO dto = reservationService.getReservation(id);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @POST
    @Transactional
    public Response create(@Valid @NotNull ReservationRequest request) {
        return Response.status(Response.Status.CREATED).entity(reservationService.createReservation(request)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, @Valid @NotNull ReservationRequest request) {
        ReservationDTO dto = reservationService.updateReservation(id, request);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        reservationService.deleteReservation(id);
        return Response.noContent().build();
    }
}
