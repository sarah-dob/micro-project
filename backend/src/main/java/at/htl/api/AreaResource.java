package at.htl.api;

import at.htl.model.area.AreaDTO;
import at.htl.model.area.AreaRequest;
import at.htl.workloads.area.AreaService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/areas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AreaResource {

    @Inject
    AreaService areaService;

    @GET
    public List<AreaDTO> getAll() {
        return areaService.getAllAreas();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        AreaDTO dto = areaService.getArea(id);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @POST
    @Transactional
    public Response create(@Valid @NotNull AreaRequest request) {
        return Response.status(Response.Status.CREATED).entity(areaService.createArea(request)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, @Valid @NotNull AreaRequest request) {
        AreaDTO dto = areaService.updateArea(id, request);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        areaService.deleteArea(id);
        return Response.noContent().build();
    }
}
