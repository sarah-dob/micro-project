package at.htl.api;

import at.htl.model.restauranttable.RestaurantTableDTO;
import at.htl.model.restauranttable.RestaurantTableRequest;
import at.htl.workloads.restauranttable.RestaurantTableService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/tables")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RestaurantTableResource {

    @Inject
    RestaurantTableService tableService;

    @GET
    public List<RestaurantTableDTO> getAll(@QueryParam("areaId") Long areaId,
                                           @QueryParam("minSeats") Integer minSeats) {
        if (areaId != null) return tableService.getTablesByArea(areaId);
        if (minSeats != null) return tableService.getTablesWithMinimumSeats(minSeats);
        return tableService.getAllTables();
    }

    @GET
    @Path("/number/{tableNumber}")
    public Response getByNumber(@PathParam("tableNumber") Integer tableNumber) {
        RestaurantTableDTO dto = tableService.getTableByNumber(tableNumber);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        RestaurantTableDTO dto = tableService.getTable(id);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @POST
    @Transactional
    public Response create(@Valid @NotNull RestaurantTableRequest request) {
        return Response.status(Response.Status.CREATED).entity(tableService.createTable(request)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, @Valid @NotNull RestaurantTableRequest request) {
        RestaurantTableDTO dto = tableService.updateTable(id, request);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        tableService.deleteTable(id);
        return Response.noContent().build();
    }
}
