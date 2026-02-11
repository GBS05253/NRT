package com.training.jaxrs.inheritance;

import io.swagger.annotations.*;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.training.jaxrs.models.Product;

import java.util.*;

/**
 * ProductResource EXTENDS BaseResource.
 * 
 * DEMONSTRATES INHERITANCE:
 * 1. @Path IS specified here (not inherited from parent)
 * 2. @Produces/@Consumes ARE inherited from BaseResource
 * 3. getResourceInfo() and healthCheck() ARE inherited with their annotations
 * 4. options() is OVERRIDDEN with different behavior
 */
@Path("/products")
@Api(value = "Products", description = "Product management with inheritance demonstration")
public class ProductResource extends BaseResource<Product> {

    private static Map<Long, Product> productDatabase = new HashMap<>();
    private static Long idCounter = 1L;

    static {
        productDatabase.put(1L, new Product(1L, "Laptop", 999.99, "Electronics"));
        productDatabase.put(2L, new Product(2L, "Desk Chair", 299.99, "Furniture"));
        productDatabase.put(3L, new Product(3L, "Notebook", 12.99, "Stationery"));
        idCounter = 4L;
    }

    @Override
    protected String getEntityName() {
        return "Product";
    }

    /**
     * GET /api/products
     * 
     * This is a NEW method in the subclass - needs its own @GET.
     */
    @GET
    @ApiOperation(value = "Get all products", notes = "Returns all products in the system", response = Product.class, responseContainer = "List")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved products")
    })
    public List<Product> getAllProducts() {
        return new ArrayList<>(productDatabase.values());
    }

    /**
     * GET /api/products/{id}
     */
    @GET
    @Path("/{id}")
    @ApiOperation(value = "Get product by ID", notes = "Returns a specific product", response = Product.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved product"),
        @ApiResponse(code = 404, message = "Product not found")
    })
    public Response getProductById(
            @ApiParam(value = "Product ID", required = true) @PathParam("id") Long id) {
        Product product = productDatabase.get(id);
        if (product == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Product not found\"}")
                    .build();
        }
        return Response.ok(product).build();
    }


    /**
     * OVERRIDING the parent's options() method.
     * 
     * When you override a method, you MUST re-declare the JAX-RS annotations!
     * The @OPTIONS annotation is NOT inherited when you override.
     */
    @Override
    @OPTIONS  // Must re-declare because we're overriding
    @ApiOperation(value = "Get allowed methods", notes = "Returns allowed HTTP methods for this resource (demonstrates annotation override)")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully returned allowed methods")
    })
    public Response options() {
        return Response.ok()
                .header("Allow", "GET, POST, OPTIONS")  // Different from parent
                .header("X-Resource", "Product")
                .header("X-Custom-Header", "This is overridden")
                .build();
    }

    @Override
    @GET
    @Path("/health")  // Must re-declare @Path if you want to change it (not inherited)
    public Response healthCheck(){
        return Response.ok("{\"status\": \"Not bad\", \"resource\": \"Product (overridden)\"}").build();
    }

    // -------------------------------------------------------------------------
    // INHERITED ENDPOINTS (from BaseResource):
    // - GET /api/products/info    → getResourceInfo()
    // - GET /api/products/health  → healthCheck()
    // These work WITHOUT declaring them here!
    // -------------------------------------------------------------------------
}
