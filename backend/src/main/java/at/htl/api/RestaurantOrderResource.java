package at.htl.api;

import at.htl.model.restaurantorder.RestaurantOrderDTO;
import at.htl.model.restaurantorder.RestaurantOrderRequest;
import at.htl.workloads.order.OrderStatus;
import at.htl.workloads.order.RestaurantOrderService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RestaurantOrderResource {

    @Inject
    RestaurantOrderService orderService;

    @GET
    public List<RestaurantOrderDTO> getAll(@QueryParam("tableId") Long tableId,
                                           @QueryParam("waiterId") Long waiterId,
                                           @QueryParam("customerId") Long customerId,
                                           @QueryParam("status") OrderStatus status) {
        if (tableId != null) return orderService.getOrdersByTable(tableId);
        if (waiterId != null) return orderService.getOrdersByWaiter(waiterId);
        if (customerId != null) return orderService.getOrdersByCustomer(customerId);
        if (status != null) return orderService.getOrdersByStatus(status);
        return orderService.getAllOrders();
    }

    @GET
    @Path("/revenue")
    public List<Object[]> getRevenueByWaiter(@QueryParam("from") LocalDateTime from,
                                             @QueryParam("to") LocalDateTime to,
                                             @QueryParam("minRevenue") @DefaultValue("0") BigDecimal minRevenue) {
        return orderService.getRevenueByWaiter(from, to, minRevenue);
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        RestaurantOrderDTO dto = orderService.getOrder(id);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @POST
    @Transactional
    public Response create(@Valid @NotNull RestaurantOrderRequest request) {
        return Response.status(Response.Status.CREATED).entity(orderService.createOrder(request)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, @Valid @NotNull RestaurantOrderRequest request) {
        RestaurantOrderDTO dto = orderService.updateOrder(id, request);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        orderService.deleteOrder(id);
        return Response.noContent().build();
    }
}
