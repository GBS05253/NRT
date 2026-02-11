package com.training.jaxrs.subresources;

import com.training.jaxrs.models.Address;
import io.swagger.annotations.*;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import java.util.*;

/**
 * =============================================================================
 * SUB-RESOURCE CLASS
 * =============================================================================
 * 
 * This class is a SUB-RESOURCE - it's returned by a sub-resource locator method.
 * 
 * IMPORTANT DIFFERENCES from regular resources:
 * 1. NO @Path at class level (path is defined by the locator method)
 * 2. NOT a singleton - new instance created for each request
 * 3. Can receive context from parent (like userId)
 * 
 * When UserResource.getAddressResource() is called for path:
 *   /api/users/{userId}/addresses
 * 
 * This class then handles:
 *   GET    /api/users/{userId}/addresses      → getAllAddresses()
 *   GET    /api/users/{userId}/addresses/{id} → getAddressById()
 *   POST   /api/users/{userId}/addresses      → createAddress()
 *   PUT    /api/users/{userId}/addresses/{id} → updateAddress()
 *   DELETE /api/users/{userId}/addresses/{id} → deleteAddress()
 */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AddressResource {

    private final Long userId;
    
    // Simulated database - in real app, this would be a proper data store
    private static Map<Long, Map<Long, Address>> addressDatabase = new HashMap<>();
    private static Long idCounter = 1L;

    // Initialize with sample data
    static {
        Map<Long, Address> user1Addresses = new HashMap<>();
        user1Addresses.put(1L, new Address(1L, "HOME", "123 Main St", "New York", "NY", "10001"));
        user1Addresses.put(2L, new Address(2L, "OFFICE", "456 Business Ave", "New York", "NY", "10002"));
        addressDatabase.put(1L, user1Addresses);

        Map<Long, Address> user2Addresses = new HashMap<>();
        user2Addresses.put(3L, new Address(3L, "HOME", "789 Oak Lane", "Los Angeles", "CA", "90001"));
        addressDatabase.put(2L, user2Addresses);
        
        idCounter = 4L;
    }

    /**
     * Constructor receives userId from the parent resource.
     * This is how context flows from parent to sub-resource.
     */
    public AddressResource(Long userId) {
        this.userId = userId;
    }

    /**
     * GET /api/users/{userId}/addresses
     * 
     * Get all addresses for a specific user.
     */
    @GET
    @ApiOperation(value = "Get all addresses", notes = "Returns all addresses for the user", response = Address.class, responseContainer = "List")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved addresses")
    })
    public List<Address> getAllAddresses() {
        Map<Long, Address> userAddresses = addressDatabase.getOrDefault(userId, new HashMap<>());
        return new ArrayList<>(userAddresses.values());
    }

    /**
     * GET /api/users/{userId}/addresses/{addressId}
     * 
     * Get a specific address for a user.
     */
    @GET
    @Path("/{addressId}")
    @ApiOperation(value = "Get address by ID", notes = "Returns a specific address", response = Address.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved address"),
        @ApiResponse(code = 404, message = "Address not found")
    })
    public Response getAddressById(
            @ApiParam(value = "Address ID", required = true) @PathParam("addressId") Long addressId) {
        Map<Long, Address> userAddresses = addressDatabase.get(userId);
        if (userAddresses == null || !userAddresses.containsKey(addressId)) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Address not found\"}")
                    .build();
        }
        return Response.ok(userAddresses.get(addressId)).build();
    }

    /**
     * POST /api/users/{userId}/addresses
     * 
     * Create a new address for the user.
     */
    @POST
    @ApiOperation(value = "Create address", notes = "Creates a new address for the user", response = Address.class)
    @ApiResponses(value = {
        @ApiResponse(code = 201, message = "Address created successfully"),
        @ApiResponse(code = 400, message = "Invalid address data")
    })
    public Response createAddress(
            @ApiParam(value = "Address to create", required = true) Address address) {
        address.setId(idCounter++);
        
        addressDatabase.computeIfAbsent(userId, k -> new HashMap<>());
        addressDatabase.get(userId).put(address.getId(), address);
        
        return Response.status(Response.Status.CREATED)
                .entity(address)
                .build();
    }
}

