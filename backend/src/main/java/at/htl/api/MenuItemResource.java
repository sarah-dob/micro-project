package at.htl.api;

import at.htl.model.menuitem.MenuItemDTO;
import at.htl.model.menuitem.MenuItemRequest;
import at.htl.workloads.menuitem.MenuItemService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;
import java.util.List;

@Path("/menu-items")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MenuItemResource {

    @Inject
    MenuItemService menuItemService;

    @GET
    public List<MenuItemDTO> getAll(@QueryParam("categoryId") Long categoryId,
                                    @QueryParam("available") Boolean available,
                                    @QueryParam("maxPrice") BigDecimal maxPrice) {
        if (categoryId != null) return menuItemService.getMenuItemsByCategory(categoryId);
        if (Boolean.TRUE.equals(available)) return menuItemService.getAvailableMenuItems();
        if (maxPrice != null) return menuItemService.getMenuItemsCheaperThan(maxPrice);
        return menuItemService.getAllMenuItems();
    }

    @GET
    @Path("/popular")
    public List<Object[]> getPopular(@QueryParam("minQuantity") @DefaultValue("1") Integer minQuantity) {
        return menuItemService.getPopularMenuItems(minQuantity);
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        MenuItemDTO dto = menuItemService.getMenuItem(id);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @POST
    @Transactional
    public Response create(@Valid @NotNull MenuItemRequest request) {
        return Response.status(Response.Status.CREATED).entity(menuItemService.createMenuItem(request)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, @Valid @NotNull MenuItemRequest request) {
        MenuItemDTO dto = menuItemService.updateMenuItem(id, request);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        menuItemService.deleteMenuItem(id);
        return Response.noContent().build();
    }
}
