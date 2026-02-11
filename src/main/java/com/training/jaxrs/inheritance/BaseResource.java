package com.training.jaxrs.inheritance;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * =============================================================================
 * TOPIC 5: ANNOTATION INHERITANCE AND OVERRIDING
 * =============================================================================
 * 
 * JAX-RS supports annotation inheritance with specific rules:
 * 
 * INHERITANCE RULES:
 * 1. @Path is NOT inherited from class to class
 * 2. HTTP method annotations (@GET, @POST, etc.) ARE inherited
 * 3. @Produces and @Consumes ARE inherited
 * 4. Parameter annotations (@PathParam, @QueryParam) ARE inherited
 * 
 * OVERRIDING RULES:
 * 1. If a subclass overrides a method, it must re-declare ALL annotations
 * 2. Annotations on interfaces are inherited by implementing classes
 * 3. Class-level annotations apply to all methods unless overridden
 * 
 * This is an ABSTRACT BASE RESOURCE demonstrating reusable patterns.
 */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public abstract class BaseResource<T> {

    /**
     * Template method pattern - subclasses provide the entity name.
     */
    protected abstract String getEntityName();

    /**
     * GET - This annotation WILL be inherited by subclasses.
     * Subclasses can use this method without adding @GET again.
     */
    @GET
    @Path("/info")
    public Response getResourceInfo() {
        String info = "{\"resource\": \"" + getEntityName() + "\", \"version\": \"1.0\"}";
        return Response.ok(info).build();
    }

    /**
     * GET /health - Common health check endpoint.
     * Inherited by all subclasses.
     */
    @GET
    @Path("/health")
    public Response healthCheck() {
        return Response.ok("{\"status\": \"healthy\", \"resource\": \"" + getEntityName() + "\"}").build();
    }

    /**
     * OPTIONS - Return allowed methods.
     * This is inherited, but subclasses can override with different allowed methods.
     */
    @OPTIONS
    public Response options() {
        return Response.ok()
                .header("Allow", "GET, POST, PUT, DELETE, OPTIONS")
                .header("X-Resource", getEntityName())
                .build();
    }
}
