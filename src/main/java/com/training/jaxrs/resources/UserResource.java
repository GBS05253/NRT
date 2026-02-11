package com.training.jaxrs.resources;

import com.training.jaxrs.models.User;
import com.training.jaxrs.subresources.AddressResource;
import io.swagger.annotations.*;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =============================================================================
 * TOPIC 2: THE @Path ANNOTATION
 * =============================================================================
 * 
 * The @Path annotation maps a URI path to this resource class.
 * 
 * @Path("/users") means this class handles all requests to:
 *   - http://localhost:8090/api/users
 *   - http://localhost:8090/api/users/{id}
 *   - http://localhost:8090/api/users/{id}/addresses
 *   - etc.
 * 
 * PATH PARAMETERS:
 * - Use {paramName} in the path to capture dynamic values
 * - Example: @Path("/{id}") captures the user ID from the URL
 * - Access the value using @PathParam("id")
 * 
 * =============================================================================
 * TOPIC 3: HTTP METHOD ANNOTATIONS
 * =============================================================================
 * 
 * JAX-RS provides annotations to handle different HTTP methods:
 * 
 * @GET    - Retrieve resource(s) - Should be idempotent, no side effects
 * @POST   - Create a new resource - Not idempotent
 * @PUT    - Update/Replace a resource - Should be idempotent
 * @DELETE - Remove a resource - Should be idempotent
 * @PATCH  - Partial update - Not always idempotent
 * @HEAD   - Same as GET but returns only headers
 * @OPTIONS- Returns allowed HTTP methods
 */
@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Api(value = "Users", description = "User management operations")
public class UserResource {

    // In-memory storage for demonstration
    private static Map<Long, User> userDatabase = new HashMap<>();
    private static Long idCounter = 1L;

    // Initialize with sample data
    static {
        userDatabase.put(1L, new User(1L, "John Doe", "john@example.com", "Engineering"));
        userDatabase.put(2L, new User(2L, "Jane Smith", "jane@example.com", "Marketing"));
        userDatabase.put(3L, new User(3L, "Bob Wilson", "bob@example.com", "Engineering"));
        idCounter = 4L;
    }

    /**
     * GET /api/users
     * 
     * Retrieves all users.
     * 
     * @GET annotation indicates this method handles HTTP GET requests.
     * No additional @Path means it handles the root path "/users"
     */
    @GET
    @ApiOperation(value = "Get all users", notes = "Returns a list of all users in the system")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved users", response = User.class, responseContainer = "List")
    })
    public List<User> getAllUsers() {
        return new ArrayList<>(userDatabase.values());
    }

    /**
     * GET /api/users/{id}
     * 
     * Retrieves a specific user by ID.
     * 
     * @Path("/{id}") - Appends to class-level path, making full path "/users/{id}"
     * @PathParam("id") - Extracts the {id} value from the URL
     * 
     * Example: GET /api/users/1 → id = 1
     */
    @GET
    @Path("/{id}")
    @ApiOperation(value = "Get user by ID", notes = "Returns a single user")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved user", response = User.class),
        @ApiResponse(code = 404, message = "User not found")
    })
    public Response getUserById(
            @ApiParam(value = "User ID", required = true) @PathParam("id") Long id) {
        User user = userDatabase.get(id);
        if (user == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"User not found\"}")
                    .build();
        }
        return Response.ok(user).build();
    }

    /**
     * POST /api/users
     * 
     * Creates a new user.
     * 
     * @POST annotation indicates this method handles HTTP POST requests.
     * The request body is automatically deserialized to a User object.
     */
    @POST
    @ApiOperation(value = "Create a new user", notes = "Creates a new user in the system", response = User.class)
    @ApiResponses(value = {
        @ApiResponse(code = 201, message = "User created successfully"),
        @ApiResponse(code = 400, message = "Invalid user data")
    })
    public Response createUser(
            @ApiParam(value = "User object to create", required = true) User user) {
        user.setId(idCounter++);
        userDatabase.put(user.getId(), user);
        return Response.status(Response.Status.CREATED)
                .entity(user)
                .build();
    }

    /**
     * PUT /api/users/{id}
     * 
     * Updates an existing user (full replacement).
     * 
     * @PUT should replace the entire resource.
     * The request must contain all fields of the user.
     */
    @PUT
    @Path("/{id}")
    @ApiOperation(value = "Update user", notes = "Updates an existing user (full replacement)", response = User.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "User updated successfully"),
        @ApiResponse(code = 404, message = "User not found")
    })
    public Response updateUser(
            @ApiParam(value = "User ID", required = true) @PathParam("id") Long id,
            @ApiParam(value = "Updated user data", required = true) User user) {
        if (!userDatabase.containsKey(id)) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"User not found\"}")
                    .build();
        }
        user.setId(id);
        userDatabase.put(id, user);
        return Response.ok(user).build();
    }

    /**
     * DELETE /api/users/{id}
     * 
     * Deletes a user.
     * 
     * @DELETE removes the resource. Should be idempotent - 
     * calling it multiple times should have the same effect as calling once.
     */
    @DELETE
    @Path("/{id}")
    @ApiOperation(value = "Delete user", notes = "Deletes a user from the system")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "User deleted successfully"),
        @ApiResponse(code = 404, message = "User not found")
    })
    public Response deleteUser(
            @ApiParam(value = "User ID", required = true) @PathParam("id") Long id) {
        User removed = userDatabase.remove(id);
        if (removed == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"User not found\"}")
                    .build();
        }
        return Response.noContent().build();
    }

    /**
     * =============================================================================
     * TOPIC 4: SUB-RESOURCE LOCATORS
     * =============================================================================
     * 
     * A Sub-Resource Locator is a method that:
     * 1. Has @Path annotation
     * 2. Does NOT have an HTTP method annotation (@GET, @POST, etc.)
     * 3. Returns another resource class that handles the sub-path
     * 
     * This enables hierarchical resource structures:
     * /users/{userId}/addresses → AddressResource handles address operations
     * 
     * The returned resource class will handle the remaining path.
     */
    @Path("/{userId}/addresses")
    @ApiOperation(value = "Access user addresses", notes = "Sub-resource locator for user addresses")
    public AddressResource getAddressResource(
            @ApiParam(value = "User ID", required = true) @PathParam("userId") Long userId) {
        // Verify user exists
        if (!userDatabase.containsKey(userId)) {
            throw new NotFoundException("User not found with ID: " + userId);
        }
        // Return the sub-resource which will handle /addresses paths
        return new AddressResource(userId);
    }
}
