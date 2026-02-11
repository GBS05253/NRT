package com.training.jaxrs.interfaces;

import io.swagger.annotations.*;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.training.jaxrs.models.Department;

import java.util.*;

/**
 * DepartmentResource implements CrudOperations interface.
 * 
 * DEMONSTRATES:
 * - Annotations from interface methods are inherited
 * - @Path must be declared on the class (not inherited from interface)
 * - @Produces/@Consumes are class-level here
 */
@Path("/departments")
@Api(value = "Departments", description = "Department CRUD operations via interface inheritance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DepartmentResource implements CrudOperations<Department, Long> {

    private static Map<Long, Department> database = new HashMap<>();
    private static Long idCounter = 1L;

    static {
        database.put(1L, new Department(1L, "Engineering", "Software Development"));
        database.put(2L, new Department(2L, "Marketing", "Brand and Marketing"));
        database.put(3L, new Department(3L, "HR", "Human Resources"));
        idCounter = 4L;
    }

    /**
     * No need to add @GET - it's inherited from the interface!
     */
    @Override
    @ApiOperation(value = "Get all departments", notes = "Returns all departments in the system", response = Department.class, responseContainer = "List")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved departments")
    })
    public List<Department> getAll() {
        return new ArrayList<>(database.values());
    }

    /**
     * No need to add @GET @Path("/{id}") - inherited from interface!
     * But @PathParam must be present (parameter annotations are method-specific)
     */
    @Override
    @ApiOperation(value = "Get department by ID", notes = "Returns a specific department", response = Department.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved department"),
        @ApiResponse(code = 404, message = "Department not found")
    })
    public Response getById(
            @ApiParam(value = "Department ID", required = true) @PathParam("id") Long id) {
        Department dept = database.get(id);
        if (dept == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Department not found\"}")
                    .build();
        }
        return Response.ok(dept).build();
    }

    /**
     * @POST is inherited from interface.
     */
    @Override
    @ApiOperation(value = "Create department", notes = "Creates a new department", response = Department.class)
    @ApiResponses(value = {
        @ApiResponse(code = 201, message = "Department created successfully"),
        @ApiResponse(code = 400, message = "Invalid department data")
    })
    public Response create(
            @ApiParam(value = "Department to create", required = true) Department entity) {
        entity.setId(idCounter++);
        database.put(entity.getId(), entity);
        return Response.status(Response.Status.CREATED).entity(entity).build();
    }

    /**
     * @PUT @Path("/{id}") inherited from interface.
     */
    @Override
    @ApiOperation(value = "Update department", notes = "Updates an existing department", response = Department.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Department updated successfully"),
        @ApiResponse(code = 404, message = "Department not found")
    })
    public Response update(
            @ApiParam(value = "Department ID", required = true) @PathParam("id") Long id,
            @ApiParam(value = "Updated department data", required = true) Department entity) {
        if (!database.containsKey(id)) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Department not found\"}")
                    .build();
        }
        entity.setId(id);
        database.put(id, entity);
        return Response.ok(entity).build();
    }

    /**
     * @DELETE @Path("/{id}") inherited from interface.
     */
    @Override
    @ApiOperation(value = "Delete department", notes = "Deletes a department")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "Department deleted successfully"),
        @ApiResponse(code = 404, message = "Department not found")
    })
    public Response delete(
            @ApiParam(value = "Department ID", required = true) @PathParam("id") Long id) {
        if (database.remove(id) == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Department not found\"}")
                    .build();
        }
        return Response.noContent().build();
    }

    /**
     * Additional method specific to DepartmentResource.
     * This needs its own annotations since it's not in the interface.
     */
    @GET
    @Path("/search")
    @ApiOperation(value = "Search departments", notes = "Search departments by name", response = Department.class, responseContainer = "List")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved search results")
    })
    public List<Department> searchByName(
            @ApiParam(value = "Department name to search", required = true) @QueryParam("name") String name) {
        List<Department> results = new ArrayList<>();
        for (Department dept : database.values()) {
            if (dept.getName().toLowerCase().contains(name.toLowerCase())) {
                results.add(dept);
            }
        }
        return results;
    }
}
