package at.htl.api;

import at.htl.model.menucategory.MenuCategoryDTO;
import at.htl.model.menucategory.MenuCategoryRequest;
import at.htl.workloads.menucategory.MenuCategoryService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/menu-categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MenuCategoryResource {

    @Inject
    MenuCategoryService menuCategoryService;

    @GET
    public List<MenuCategoryDTO> getAll() {
        return menuCategoryService.getAllMenuCategories();
    }

    @GET
    @Path("/item-counts")
    public List<Object[]> getItemCounts() {
        return menuCategoryService.getMenuItemCountByCategory();
    }

    @GET
    @Path("/by-name/{name}")
    public Response getByName(@PathParam("name") String name) {
        MenuCategoryDTO dto = menuCategoryService.getMenuCategoryByName(name);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        MenuCategoryDTO dto = menuCategoryService.getMenuCategory(id);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @POST
    @Transactional
    public Response create(@Valid @NotNull MenuCategoryRequest request) {
        return Response.status(Response.Status.CREATED).entity(menuCategoryService.createMenuCategory(request)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, @Valid @NotNull MenuCategoryRequest request) {
        MenuCategoryDTO dto = menuCategoryService.updateMenuCategory(id, request);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        menuCategoryService.deleteMenuCategory(id);
        return Response.noContent().build();
    }
}
