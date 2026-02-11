# JAX-RS Training Guide

## Complete Guide for REST API Development with JAX-RS

---

## Table of Contents

1. [Introduction to JAX-RS](#1-introduction-to-jax-rs)
2. [Dispatching Requests to Methods](#2-dispatching-requests-to-methods)
3. [The Application Path](#3-the-application-path)
4. [The @Path Annotation](#4-the-path-annotation)
5. [HTTP Method Annotations](#5-http-method-annotations)
6. [Sub-Resource Locators](#6-sub-resource-locators)
7. [Annotation Inheritance and Overriding](#7-annotation-inheritance-and-overriding)
8. [Quick Reference](#8-quick-reference)

---

## 1. Introduction to JAX-RS

### What is JAX-RS?

**JAX-RS** (Java API for RESTful Web Services) is the standard Java API for creating RESTful web services. It's part of Jakarta EE (formerly Java EE).

### Key Concepts

- **Resource**: A Java class that handles HTTP requests
- **Resource Method**: A method that handles a specific HTTP request
- **Annotations**: Metadata that tells JAX-RS how to route requests

### Popular Implementations

| Implementation | Used By |
|---------------|---------|
| Jersey | GlassFish, default reference implementation |
| RESTEasy | WildFly, JBoss |
| Apache CXF | Various enterprise applications |

---

## 2. Dispatching Requests to Methods

### How Does Request Routing Work?

When a client sends an HTTP request, JAX-RS uses a **multi-step process** to find the right method:

```
HTTP Request
     ↓
┌────────────────────────────────────────┐
│ Step 1: Match Application Path         │
│         (/api from @ApplicationPath)   │
└────────────────────────────────────────┘
     ↓
┌────────────────────────────────────────┐
│ Step 2: Match Resource Class           │
│         (@Path on class)               │
└────────────────────────────────────────┘
     ↓
┌────────────────────────────────────────┐
│ Step 3: Match Resource Method          │
│         (@Path on method + HTTP verb)  │
└────────────────────────────────────────┘
     ↓
┌────────────────────────────────────────┐
│ Step 4: Match Content Type             │
│         (@Produces, @Consumes)         │
└────────────────────────────────────────┘
     ↓
Execute Method → Return Response
```

### Example Walkthrough

**Request:** `GET http://localhost:8090/api/users/1`

```
1. /api        → Matches @ApplicationPath("/api")
2. /users      → Matches @Path("/users") on UserResource
3. /1          → Matches @Path("/{id}") on getUserById()
4. GET         → Matches @GET annotation
5. Accept: JSON → Matches @Produces(APPLICATION_JSON)
```

### What Happens When No Match?

| Situation | Response |
|-----------|----------|
| No matching path | 404 Not Found |
| No matching HTTP method | 405 Method Not Allowed |
| No matching content type | 406 Not Acceptable |
| No matching request body type | 415 Unsupported Media Type |

---

## 3. The Application Path

### Purpose

`@ApplicationPath` defines the **base URI** for ALL REST endpoints in your application.

### Syntax

```java
@ApplicationPath("/api")
public class RestApplication extends Application {
    // Configuration here
}
```

### Visual Representation

```
Server: http://localhost:8090
                    ↓
@ApplicationPath("/api")     → http://localhost:8090/api
                    ↓
@Path("/users")              → http://localhost:8090/api/users
                    ↓
@Path("/{id}")               → http://localhost:8090/api/users/123
```

### Common Patterns

```java
// Simple API path
@ApplicationPath("/api")

// Versioned API
@ApplicationPath("/api/v1")
@ApplicationPath("/api/v2")

// Multiple words
@ApplicationPath("/rest-api")
```

### When NOT Using @ApplicationPath

If you don't use `@ApplicationPath`, configure in `web.xml`:

```xml
<servlet-mapping>
    <servlet-name>javax.ws.rs.core.Application</servlet-name>
    <url-pattern>/api/*</url-pattern>
</servlet-mapping>
```

### See It In Action

📁 **File:** `src/main/java/com/training/jaxrs/application/RestApplication.java`

---

## 4. The @Path Annotation

### Purpose

`@Path` maps a **URI template** to a resource class or method.

### Usage Levels

```java
@Path("/users")                    // Class level - base path
public class UserResource {
    
    @Path("/{id}")                 // Method level - appended to class path
    public User getUser(...) { }
}
```

**Result:** `/api/users/{id}`

### Path Parameter Syntax

#### Basic Parameter

```java
@Path("/{id}")
public Response getById(@PathParam("id") Long id) { }
```

#### Multiple Parameters

```java
@Path("/{category}/{productId}")
public Response getProduct(
    @PathParam("category") String category,
    @PathParam("productId") Long productId) { }
```

#### With Regex Constraints

```java
// Only numeric IDs
@Path("/{id: [0-9]+}")

// Only alphabetic
@Path("/{name: [a-zA-Z]+}")

// Specific length
@Path("/{code: [A-Z]{3}}")

// Date format
@Path("/{date: \\d{4}-\\d{2}-\\d{2}}")
```

### Path Matching Priority

JAX-RS uses these rules when multiple paths could match:

1. **Literal characters** beat templates (`/users/admin` > `/users/{id}`)
2. **More specific regex** beats less specific
3. **More path segments** beat fewer

```java
@Path("/users/admin")      // Matches first for /users/admin
@Path("/users/{id}")       // Matches /users/123
@Path("/users/{id}/orders")// More segments
```

### Query Parameters

Use `@QueryParam` for URL query strings:

```java
// GET /api/departments/search?name=Engineering
@GET
@Path("/search")
public List<Department> searchByName(
    @QueryParam("name") String name) {
    List<Department> results = new ArrayList<>();
    for (Department dept : database.values()) {
        if (dept.getName().toLowerCase().contains(name.toLowerCase())) {
            results.add(dept);
        }
    }
    return results;
}
```

**Note:** This example is from DepartmentResource which demonstrates `@QueryParam` usage.

### See It In Action

📁 **File:** `src/main/java/com/training/jaxrs/interfaces/DepartmentResource.java` (searchByName method)

---

## 5. HTTP Method Annotations

### Overview

JAX-RS provides annotations for standard HTTP methods:

| Annotation | HTTP Method | Purpose | Idempotent? | In Training? |
|------------|-------------|---------|-------------|--------------|
| `@GET` | GET | Retrieve resource(s) | Yes | ✅ Yes |
| `@POST` | POST | Create new resource | No | ✅ Yes |
| `@PUT` | PUT | Replace/Update resource | Yes | ✅ Yes |
| `@DELETE` | DELETE | Remove resource | Yes | ✅ Yes |
| `@OPTIONS` | OPTIONS | Get allowed methods | Yes | ✅ Yes (ProductResource) |
| `@PATCH` | PATCH | Partial update | No* | ❌ Not covered |
| `@HEAD` | HEAD | Get headers only | Yes | ❌ Not covered |

**Note:** This training focuses on core HTTP methods (GET, POST, PUT, DELETE) plus OPTIONS (demonstrated in ProductResource for inheritance). PATCH and HEAD are not included to keep the 2-hour session concise.

*Idempotent = Same request, same result, no matter how many times called

### @GET - Retrieve Resources

```java
// Get all
@GET
public List<User> getAllUsers() {
    return userRepository.findAll();
}

// Get one
@GET
@Path("/{id}")
public Response getUser(@PathParam("id") Long id) {
    User user = userRepository.findById(id);
    if (user == null) {
        return Response.status(404).build();
    }
    return Response.ok(user).build();
}
```

### @POST - Create Resource

```java
@POST
public Response createUser(User user) {
    User saved = userRepository.save(user);
    
    // Return 201 Created with location header
    URI location = URI.create("/users/" + saved.getId());
    return Response.created(location).entity(saved).build();
}
```

### @PUT - Replace/Update Resource

```java
@PUT
@Path("/{id}")
public Response updateUser(@PathParam("id") Long id, User user) {
    if (!userRepository.exists(id)) {
        return Response.status(404).build();
    }
    user.setId(id);
    User updated = userRepository.save(user);
    return Response.ok(updated).build();
}
```

**PUT vs POST:**
- PUT = "Save this resource at this exact URI"
- POST = "Add this resource to the collection"

### @PATCH - Partial Update

**Note:** PATCH is not included in the training examples. PUT handles full updates in this project.

```java
// Example if you wanted to add PATCH:
@PATCH
@Path("/{id}")
public Response patchUser(@PathParam("id") Long id, User partial) {
    User existing = userRepository.findById(id);
    if (existing == null) {
        return Response.status(404).build();
    }
    
    // Only update provided fields
    if (partial.getName() != null) {
        existing.setName(partial.getName());
    }
    if (partial.getEmail() != null) {
        existing.setEmail(partial.getEmail());
    }
    
    return Response.ok(existing).build();
}
```

### @DELETE - Remove Resource

```java
@DELETE
@Path("/{id}")
public Response deleteUser(@PathParam("id") Long id) {
    boolean deleted = userRepository.delete(id);
    if (!deleted) {
        return Response.status(404).build();
    }
    return Response.noContent().build();  // 204 No Content
}
```

### @HEAD - Headers Only

**Note:** HEAD is available in JAX-RS but not included in UserResource for this training.

```java
// Example if you wanted to add HEAD:
@HEAD
@Path("/{id}")
public Response checkExists(@PathParam("id") Long id) {
    if (userRepository.exists(id)) {
        return Response.ok()
            .header("X-User-Status", "active")
            .build();
    }
    return Response.status(404).build();
}
```

### @OPTIONS - Allowed Methods

**See OPTIONS in action:** ProductResource overrides the OPTIONS method to demonstrate inheritance!

```java
// Example from ProductResource.java
@Override
@OPTIONS  // Must re-declare when overriding
public Response options() {
    return Response.ok()
        .header("Allow", "GET, POST, OPTIONS")
        .header("X-Resource", "Product")
        .header("X-Custom-Header", "This is overridden")
        .build();
}
```

### Content Type Annotations

```java
@GET
@Produces(MediaType.APPLICATION_JSON)    // Response type
@Consumes(MediaType.APPLICATION_JSON)    // Request body type
public Response getData(RequestBody body) { }

// Multiple types
@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
```

### Response Object

The `Response` class gives fine-grained control:

```java
return Response.ok(entity)                    // 200 OK
return Response.status(201).entity(data)      // 201 Created
return Response.created(uri)                  // 201 with Location
return Response.noContent()                   // 204 No Content
return Response.status(404)                   // 404 Not Found
return Response.status(Response.Status.BAD_REQUEST)

// With headers
return Response.ok(entity)
    .header("X-Custom-Header", "value")
    .type(MediaType.APPLICATION_JSON)
    .build();
```

### See It In Action

📁 **File:** `src/main/java/com/training/jaxrs/resources/UserResource.java`

---

## 6. Sub-Resource Locators

### What Are They?

A **Sub-Resource Locator** is a method that:
1. Has `@Path` annotation
2. Does **NOT** have an HTTP method annotation
3. Returns another resource class

### Purpose

- Handle **hierarchical/nested** resources
- Reuse resource classes
- Pass context from parent to child

### Syntax

**Parent Resource:**
```java
@Path("/users")
public class UserResource {
    
    // Sub-resource locator - NO @GET, @POST, etc.
    @Path("/{userId}/addresses")
    public AddressResource getAddresses(@PathParam("userId") Long userId) {
        return new AddressResource(userId);
    }
}
```

**Sub-Resource:**
```java
// Note: NO @Path at class level!
public class AddressResource {
    private Long userId;
    
    public AddressResource(Long userId) {
        this.userId = userId;
    }
    
    @GET
    public List<Address> getAll() {
        return addressRepo.findByUserId(userId);
    }
    
    @GET
    @Path("/{addressId}")
    public Address getOne(@PathParam("addressId") Long addressId) {
        return addressRepo.findByUserIdAndId(userId, addressId);
    }
    
    @POST
    public Response create(Address address) {
        address.setUserId(userId);
        return Response.created(...).build();
    }
}
```

### Request Flow

```
GET /api/users/1/addresses/2

1. /api           → @ApplicationPath
2. /users         → UserResource class
3. /1/addresses   → getAddresses(1) returns AddressResource
4. /2             → AddressResource.getOne(2)
5. GET            → @GET annotation matches
```

### Visual Flow

```
┌─────────────────┐    returns    ┌──────────────────┐
│  UserResource   │──────────────▶│ AddressResource  │
│                 │               │                  │
│ @Path("/users") │               │ (no class @Path) │
│                 │               │                  │
│ getAddresses()  │               │ @GET getAll()    │
│ @Path("/{id}/   │               │ @GET @Path("/{x}")│
│     addresses") │               │ @POST create()   │
└─────────────────┘               └──────────────────┘
```

### Key Points

| Aspect | Parent Resource | Sub-Resource |
|--------|-----------------|--------------|
| @Path on class | Required | NOT used |
| HTTP annotations | On other methods | Required on methods |
| Lifecycle | Singleton (usually) | New instance per request |
| Context | Provides | Receives via constructor |

### When to Use

✅ **Good use cases:**
- `/users/{id}/orders`
- `/departments/{id}/employees`
- `/posts/{id}/comments`

❌ **Don't overuse for:**
- Simple single-level resources
- When no context needs to flow down

### See It In Action

📁 **File:** `src/main/java/com/training/jaxrs/resources/UserResource.java` (locator method)
📁 **File:** `src/main/java/com/training/jaxrs/subresources/AddressResource.java`

---

## 7. Annotation Inheritance and Overriding

### Overview

JAX-RS has specific rules about which annotations are inherited:

| Annotation | Inherited? | Notes |
|------------|------------|-------|
| `@Path` (class) | ❌ No | Must declare on each class |
| `@Path` (method) | ✅ Yes | Inherited from interface/superclass |
| `@GET, @POST, etc.` | ✅ Yes | HTTP method annotations are inherited |
| `@Produces` | ✅ Yes | Content type annotations inherited |
| `@Consumes` | ✅ Yes | Content type annotations inherited |
| `@PathParam, @QueryParam` | ✅ Yes | Parameter annotations inherited |

### Inheritance from Abstract Classes

**Base Class:**
```java
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public abstract class BaseResource<T> {
    
    @GET
    @Path("/info")
    public Response getInfo() {
        return Response.ok("{\"status\":\"ok\"}").build();
    }
    
    @GET
    @Path("/health")
    public Response health() {
        return Response.ok("{\"healthy\":true}").build();
    }
}
```

**Subclass:**
```java
@Path("/products")  // Must declare - NOT inherited
public class ProductResource extends BaseResource<Product> {
    
    // @Produces/@Consumes ARE inherited from parent
    
    @GET
    public List<Product> getAll() { ... }  // New method
    
    // getInfo() and health() are INHERITED with their annotations!
    // Available at /api/products/info and /api/products/health
}
```

### Inheritance from Interfaces

**Interface:**
```java
public interface CrudOperations<T, ID> {
    
    @GET
    List<T> getAll();
    
    @GET
    @Path("/{id}")
    Response getById(@PathParam("id") ID id);
    
    @POST
    Response create(T entity);
    
    @PUT
    @Path("/{id}")
    Response update(@PathParam("id") ID id, T entity);
    
    @DELETE
    @Path("/{id}")
    Response delete(@PathParam("id") ID id);
}
```

**Implementation:**
```java
@Path("/departments")  // Must declare
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DepartmentResource implements CrudOperations<Department, Long> {
    
    @Override
    public List<Department> getAll() {
        // @GET is INHERITED from interface
        return departments;
    }
    
    @Override
    public Response getById(@PathParam("id") Long id) {
        // @GET @Path("/{id}") INHERITED
        // But @PathParam must be present on parameter
        return Response.ok(departments.get(id)).build();
    }
    
    // ... other methods
}
```

### Overriding Rules

**CRITICAL:** When overriding a method, you must **re-declare** JAX-RS annotations:

```java
public abstract class BaseResource {
    
    @OPTIONS
    public Response options() {
        return Response.ok()
            .header("Allow", "GET, POST, PUT, DELETE")
            .build();
    }
}

@Path("/products")
public class ProductResource extends BaseResource {
    
    @Override
    @OPTIONS  // ⚠️ MUST re-declare - NOT inherited when overriding!
    public Response options() {
        return Response.ok()
            .header("Allow", "GET, POST")  // Different implementation
            .build();
    }
}
```

### Best Practices

```java
// ✅ GOOD: Create a base with common functionality
public abstract class BaseResource<T> {
    @GET @Path("/health") 
    public Response health() { ... }
}

// ✅ GOOD: Use interfaces for API contracts
public interface CrudOperations<T, ID> {
    @GET List<T> getAll();
    @POST Response create(T entity);
}

// ✅ GOOD: Always declare @Path on resource classes
@Path("/items")
public class ItemResource extends BaseResource<Item> { }

// ❌ BAD: Forgetting to re-declare when overriding
@Override
public Response options() { }  // Missing @OPTIONS!

// ❌ BAD: Expecting @Path to be inherited at class level
public class ItemResource extends BaseResource { }  // No @Path - won't work!
```

### See It In Action

📁 **File:** `src/main/java/com/training/jaxrs/inheritance/BaseResource.java`
📁 **File:** `src/main/java/com/training/jaxrs/inheritance/ProductResource.java`
📁 **File:** `src/main/java/com/training/jaxrs/interfaces/CrudOperations.java`
📁 **File:** `src/main/java/com/training/jaxrs/interfaces/DepartmentResource.java`

---

## 8. Quick Reference

### Annotation Summary

```java
// Application
@ApplicationPath("/api")      // Base URI for all resources

// Resource Class
@Path("/users")               // URI path template
@Produces(APPLICATION_JSON)   // Response content type
@Consumes(APPLICATION_JSON)   // Request content type

// HTTP Methods
@GET                          // Retrieve
@POST                         // Create
@PUT                          // Update/Replace
@PATCH                        // Partial update
@DELETE                       // Remove
@HEAD                         // Headers only
@OPTIONS                      // Allowed methods

// Parameters
@PathParam("id")              // From URI path
@QueryParam("name")           // From query string
@HeaderParam("X-Token")       // From HTTP header
@CookieParam("session")       // From cookie
@FormParam("username")        // From form data
@DefaultValue("10")           // Default if not provided
@BeanParam                    // Group parameters into object
```

### Response Status Codes

```java
Response.ok(entity)                           // 200 OK
Response.status(Response.Status.CREATED)      // 201 Created
Response.noContent()                          // 204 No Content
Response.status(Response.Status.BAD_REQUEST)  // 400 Bad Request
Response.status(Response.Status.UNAUTHORIZED) // 401 Unauthorized
Response.status(Response.Status.FORBIDDEN)    // 403 Forbidden
Response.status(Response.Status.NOT_FOUND)    // 404 Not Found
Response.status(Response.Status.CONFLICT)     // 409 Conflict
Response.serverError()                        // 500 Internal Server Error
```

### Common Patterns

```java
// Standard CRUD endpoints
GET    /resources          // List all
GET    /resources/{id}     // Get one
POST   /resources          // Create
PUT    /resources/{id}     // Update
DELETE /resources/{id}     // Delete

// Nested resources
GET    /users/{userId}/orders
POST   /users/{userId}/orders

// Search/Filter
GET    /resources?status=active&limit=10

// Actions
POST   /orders/{id}/cancel
POST   /users/{id}/activate
```

---

## Next Steps

1. **Run the project** and test all endpoints
2. **Complete the exercises** in `EXERCISES.md`
3. **Experiment** by adding new resources
4. **Try edge cases** - what happens with invalid inputs?

Happy Learning! 🚀
