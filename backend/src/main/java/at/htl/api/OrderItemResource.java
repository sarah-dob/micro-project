package at.htl.api;

import at.htl.model.orderitem.OrderItemDTO;
import at.htl.model.orderitem.OrderItemRequest;
import at.htl.workloads.orderitem.OrderItemService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/order-items")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderItemResource {

    @Inject
    OrderItemService orderItemService;

    @GET
    public List<OrderItemDTO> getAll(@QueryParam("orderId") Long orderId,
                                     @QueryParam("menuItemId") Long menuItemId) {
        if (orderId != null) return orderItemService.getOrderItemsByOrder(orderId);
        if (menuItemId != null) return orderItemService.getOrderItemsByMenuItem(menuItemId);
        return orderItemService.getAllOrderItems();
    }

    @GET
    @Path("/{orderId}/{menuItemId}")
    public Response getById(@PathParam("orderId") Long orderId, @PathParam("menuItemId") Long menuItemId) {
        OrderItemDTO dto = orderItemService.getOrderItem(orderId, menuItemId);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @POST
    @Transactional
    public Response create(@Valid @NotNull OrderItemRequest request) {
        return Response.status(Response.Status.CREATED).entity(orderItemService.createOrderItem(request)).build();
    }

    @PUT
    @Path("/{orderId}/{menuItemId}")
    @Transactional
    public Response update(@PathParam("orderId") Long orderId, @PathParam("menuItemId") Long menuItemId,
                           @Valid @NotNull OrderItemRequest request) {
        OrderItemDTO dto = orderItemService.updateOrderItem(orderId, menuItemId, request);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @DELETE
    @Path("/{orderId}/{menuItemId}")
    @Transactional
    public Response delete(@PathParam("orderId") Long orderId, @PathParam("menuItemId") Long menuItemId) {
        orderItemService.deleteOrderItem(orderId, menuItemId);
        return Response.noContent().build();
    }
}
