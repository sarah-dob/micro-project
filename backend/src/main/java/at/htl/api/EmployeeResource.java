package at.htl.api;

import at.htl.model.employee.EmployeeDTO;
import at.htl.model.employee.EmployeeRequest;
import at.htl.workloads.employee.EmployeeRole;
import at.htl.workloads.employee.EmployeeService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;
import java.util.List;

@Path("/employees")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EmployeeResource {

    @Inject
    EmployeeService employeeService;

    @GET
    public List<EmployeeDTO> getAll(@QueryParam("role") EmployeeRole role,
                                    @QueryParam("lastName") String lastName,
                                    @QueryParam("minWage") BigDecimal minWage) {
        if (role != null) return employeeService.getEmployeesByRole(role);
        if (lastName != null) return employeeService.getEmployeesByLastName(lastName);
        if (minWage != null) return employeeService.getEmployeesWithHourlyWageGreaterThan(minWage);
        return employeeService.getAllEmployees();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        EmployeeDTO dto = employeeService.getEmployee(id);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @POST
    @Transactional
    public Response create(@Valid @NotNull EmployeeRequest request) {
        return Response.status(Response.Status.CREATED).entity(employeeService.createEmployee(request)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, @Valid @NotNull EmployeeRequest request) {
        EmployeeDTO dto = employeeService.updateEmployee(id, request);
        return dto == null ? Response.status(404).build() : Response.ok(dto).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        employeeService.deleteEmployee(id);
        return Response.noContent().build();
    }
}
