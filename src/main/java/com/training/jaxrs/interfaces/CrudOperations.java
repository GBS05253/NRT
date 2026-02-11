package com.training.jaxrs.interfaces;

import javax.ws.rs.*;
import javax.ws.rs.core.Response;

import java.util.List;

/**
 * =============================================================================
 * INHERITANCE FROM INTERFACES
 * =============================================================================
 * 
 * JAX-RS annotations on interface methods ARE inherited by implementing classes.
 * 
 * This is a powerful pattern for:
 * 1. Defining consistent API contracts
 * 2. Ensuring all resources follow the same patterns
 * 3. Documentation and code generation
 * 
 * NOTE: @Path on interfaces is NOT inherited at class level.
 * Each implementing class must declare its own @Path.
 */
public interface CrudOperations<T, ID> {

    /**
     * GET - List all entities.
     * Implementing class inherits @GET annotation.
     */
    @GET
    List<T> getAll();

    /**
     * GET /{id} - Get entity by ID.
     * Implementing class inherits @GET and @Path.
     */
    @GET
    @Path("/{id}")
    Response getById(@PathParam("id") ID id);

    /**
     * POST - Create new entity.
     */
    @POST
    Response create(T entity);

    /**
     * PUT /{id} - Update entity.
     */
    @PUT
    @Path("/{id}")
    Response update(@PathParam("id") ID id, T entity);

    /**
     * DELETE /{id} - Delete entity.
     */
    @DELETE
    @Path("/{id}")
    Response delete(@PathParam("id") ID id);
}
