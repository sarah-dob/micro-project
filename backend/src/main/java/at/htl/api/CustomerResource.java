package at.htl.api;

import at.htl.model.customer.CustomerDTO;
import at.htl.model.customer.CustomerRequest;
import at.htl.workloads.customer.CustomerService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerResource {

    @Inject
    CustomerService customerService;

    @GET
    public List<CustomerDTO> getAll() {
        return customerService.getAllCustomers();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        CustomerDTO dto = customerService.getCustomer(id);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @POST
    @Transactional
    public Response create(@Valid @NotNull CustomerRequest request) {
        return Response.status(Response.Status.CREATED).entity(customerService.createCustomer(request)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, @Valid @NotNull CustomerRequest request) {
        CustomerDTO dto = customerService.updateCustomer(id, request);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        customerService.deleteCustomer(id);
        return Response.noContent().build();
    }
}
