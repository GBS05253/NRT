# JAX-RS Hands-On Exercises

Complete these exercises to reinforce your understanding of JAX-RS concepts.

## Current Project Resources

Your training project includes these resources:
- **UserResource** - `/api/users` (5 endpoints + 1 sub-resource locator)
  - GET, POST, PUT, DELETE operations plus sub-resource access to addresses
- **AddressResource** - `/api/users/{userId}/addresses` (3 endpoints, sub-resource)
  - Demonstrates sub-resource pattern with GET and POST operations
- **ProductResource** - `/api/products` (5 endpoints total: 2 own + 1 overridden + 2 inherited)
  - Demonstrates abstract class inheritance from BaseResource
  - Includes inherited health and info endpoints
- **DepartmentResource** - `/api/departments` (6 endpoints)
  - Demonstrates interface inheritance from CrudOperations
  - Includes additional search endpoint

**Total: 19 endpoints available for testing**

Use these as reference when completing the exercises below.

---

## Exercise 1: Basic Resource Class (Beginner)

### Task
Create a new resource class `BookResource` that manages a collection of books.

### Requirements
1. Create a `Book` model with fields: `id`, `title`, `author`, `isbn`, `price`
2. Create `BookResource` class with path `/books`
3. Implement these endpoints:
   - `GET /api/books` - Get all books
   - `GET /api/books/{id}` - Get book by ID
   - `POST /api/books` - Create a book
   - `DELETE /api/books/{id}` - Delete a book

### Starter Code

```java
package com.training.jaxrs.exercises;

// TODO: Add necessary imports

// TODO: Add @Path annotation
public class BookResource {
    
    private static Map<Long, Book> bookDatabase = new HashMap<>();
    private static Long idCounter = 1L;
    
    // TODO: Implement GET all books
    
    // TODO: Implement GET book by ID
    
    // TODO: Implement POST create book
    
    // TODO: Implement DELETE book
}
```

### Test Your Solution

```bash
# Create a book
curl -X POST http://localhost:8090/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Clean Code","author":"Robert Martin","isbn":"978-0132350884","price":39.99}'

# Get all books
curl http://localhost:8090/api/books

# Get book by ID
curl http://localhost:8090/api/books/1

# Delete a book
curl -X DELETE http://localhost:8090/api/books/1
```

**Hint:** Look at UserResource.java for reference on how to structure your resource class.

---

## Exercise 2: Query Parameters (Beginner)

### Task
Add search functionality to the `BookResource`.

### Requirements
Add these endpoints:
- `GET /api/books/search?author=X` - Search by author name
- `GET /api/books/search?minPrice=10&maxPrice=50` - Filter by price range
- `GET /api/books/search?title=X&author=Y` - Combined search

### Hints
- Use `@QueryParam` annotation
- Use `@DefaultValue` for optional parameters
- Parameters can be combined
- **Reference:** See DepartmentResource.searchByName() method for an example

### Test Your Solution

```bash
# Search by author
curl "http://localhost:8090/api/books/search?author=Martin"

# Search by price range
curl "http://localhost:8090/api/books/search?minPrice=20&maxPrice=50"
```

---

## Exercise 3: Path Parameter Constraints (Intermediate)

### Task
Add path parameter validation using regex.

### Requirements
1. Create endpoint `GET /api/books/isbn/{isbn}` where ISBN must match format `XXX-XXXXXXXXXX` (3 digits, hyphen, 10 digits)
2. Create endpoint `GET /api/books/year/{year}` where year must be 4 digits

### Example Path Patterns

```java
// Matches only if ID is numeric
@Path("/{id: [0-9]+}")

// Matches specific format
@Path("/{isbn: \\d{3}-\\d{10}}")
```

### Test Your Solution

```bash
# Valid ISBN format
curl http://localhost:8090/api/books/isbn/978-0132350884

# Invalid format should return 404
curl http://localhost:8090/api/books/isbn/invalid
```

---

## Exercise 4: Sub-Resource Locators (Intermediate)

### Task
Create a sub-resource for book reviews (similar to UserResource → AddressResource pattern).

### Requirements
1. Create `Review` model: `id`, `rating` (1-5), `comment`, `reviewerName`
2. Create `ReviewResource` sub-resource class (NO @Path at class level)
3. Add sub-resource locator to `BookResource`
4. Endpoints:
   - `GET /api/books/{bookId}/reviews` - Get all reviews for a book
   - `GET /api/books/{bookId}/reviews/{reviewId}` - Get specific review
   - `POST /api/books/{bookId}/reviews` - Add review to book

**Reference:** See UserResource.getAddressResource() and AddressResource.java for the complete pattern.

### Structure

```java
// In BookResource.java
@Path("/{bookId}/reviews")
public ReviewResource getReviews(@PathParam("bookId") Long bookId) {
    // TODO: Return ReviewResource
}

// ReviewResource.java
public class ReviewResource {
    private Long bookId;
    
    public ReviewResource(Long bookId) {
        this.bookId = bookId;
    }
    
    // TODO: Implement review endpoints
}
```

### Test Your Solution

```bash
# Add a review
curl -X POST http://localhost:8090/api/books/1/reviews \
  -H "Content-Type: application/json" \
  -d '{"rating":5,"comment":"Excellent book!","reviewerName":"John"}'

# Get all reviews
curl http://localhost:8090/api/books/1/reviews

# Get average rating
curl http://localhost:8090/api/books/1/reviews/average
```

---

## Exercise 5: Inheritance (Intermediate)

### Task
Create a base resource class that provides common functionality (similar to BaseResource pattern).

### Requirements
1. Create `AuditableResource<T>` abstract base class with:
   - `GET /audit` - Returns audit info (creation time, version)
   - `GET /count` - Returns count of entities
   - Protected abstract method `getEntityName()`
   
2. Create `InventoryResource` that extends `AuditableResource`
   - Path: `/inventory`
   - Manages inventory items
   - Inherits audit and count endpoints

**Reference:** See BaseResource.java and ProductResource.java for inheritance patterns.

### Structure

```java
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public abstract class AuditableResource<T> {
    
    protected abstract String getEntityName();
    protected abstract int getCount();
    
    @GET
    @Path("/audit")
    public Response getAuditInfo() {
        // TODO: Return audit information
    }
    
    @GET
    @Path("/count")
    public Response getEntityCount() {
        // TODO: Return count
    }
}

@Path("/inventory")
public class InventoryResource extends AuditableResource<InventoryItem> {
    // TODO: Implement abstract methods and add CRUD operations
}
```

### Test Your Solution

```bash
# Test inherited endpoint
curl http://localhost:8090/api/inventory/audit

# Test count
curl http://localhost:8090/api/inventory/count

# Test own endpoints
curl http://localhost:8090/api/inventory
```

---

## Exercise 6: Interface-Based Resource (Intermediate)

### Task
Create a searchable resource using interface inheritance (similar to DepartmentResource pattern).

### Requirements
1. Create `Searchable<T>` interface with:
   ```java
   @GET @Path("/search")
   List<T> search(@QueryParam("q") String query);
   
   @GET @Path("/filter")
   List<T> filter(@QueryParam("field") String field, 
                  @QueryParam("value") String value);
   ```

2. Create `EmployeeResource` that implements both `CrudOperations` and `Searchable`

**Reference:** See CrudOperations.java interface and DepartmentResource.java implementation.

### Test Your Solution

```bash
# Use inherited CRUD
curl http://localhost:8090/api/employees
curl http://localhost:8090/api/employees/1

# Use search from Searchable interface
curl "http://localhost:8090/api/employees/search?q=john"
curl "http://localhost:8090/api/employees/filter?field=department&value=IT"
```

---

## Exercise 7: Complex Nested Resources (Advanced)

### Task
Create a complete e-commerce order system with multiple levels of nesting.

### Requirements

Create this resource hierarchy:
```
/api/customers/{customerId}
    /orders
        /{orderId}
            /items
                /{itemId}
            /shipping
            /payment
```

### Endpoints to Implement

```
GET    /api/customers/{id}/orders                    - List orders
POST   /api/customers/{id}/orders                    - Create order
GET    /api/customers/{id}/orders/{orderId}          - Get order
GET    /api/customers/{id}/orders/{orderId}/items    - List items
POST   /api/customers/{id}/orders/{orderId}/items    - Add item
DELETE /api/customers/{id}/orders/{orderId}/items/{itemId} - Remove item
GET    /api/customers/{id}/orders/{orderId}/shipping - Get shipping info
PUT    /api/customers/{id}/orders/{orderId}/shipping - Update shipping
POST   /api/customers/{id}/orders/{orderId}/payment  - Process payment
```

### Hints
- Create separate sub-resource classes for each level
- Pass context down through constructors
- Use sub-resource locators at each level

---

## Exercise 8: Override Behavior (Advanced)

### Task
Demonstrate annotation inheritance and overriding.

### Requirements
1. Create base class with `@OPTIONS` returning "GET, POST, PUT, DELETE"
2. Create 3 different resources extending this base:
   - `ReadOnlyResource` - Override OPTIONS to return only "GET, OPTIONS"
   - `FullAccessResource` - Use inherited OPTIONS as-is
   - `CustomResource` - Override OPTIONS with custom headers

3. Each should have a different `@Path`

### Verification
Test that:
- Inherited methods work on all subclasses
- Overridden methods show different behavior
- Non-overridden methods use parent implementation

---

## Exercise 9: Override Parent Method (Intermediate)

### Task
Demonstrate method overriding with annotation re-declaration (like ProductResource does).

### Requirements

1. Create a base resource with a `healthCheck()` method
2. Create two subclasses:
   - One uses inherited healthCheck() without override
   - One overrides healthCheck() with custom behavior
3. Remember to re-declare `@GET` annotation when overriding!

**Reference:** See ProductResource.options() for an example of overriding with annotation re-declaration.

### Test Your Override

```bash
# Test the inherited method (no override)
curl http://localhost:8090/api/resource1/health

# Test the overridden method (custom behavior)
curl http://localhost:8090/api/resource2/health

# They should return different responses!
```

---

## Exercise 10: Error Handling (Advanced)

### Task
Create a resource with proper error responses.

### Requirements
1. Return appropriate status codes:
   - 400 for invalid input
   - 404 for not found
   - 409 for conflicts (e.g., duplicate)
   - 422 for validation errors

2. Return structured error responses:
```json
{
  "error": "VALIDATION_ERROR",
  "message": "Email format is invalid",
  "field": "email",
  "timestamp": "2024-01-15T10:30:00"
}
```

3. Create custom exception classes and exception mappers

---

## Bonus Challenges

### Challenge 1: API Versioning
Implement API versioning using:
- Path versioning: `/api/v1/users`, `/api/v2/users`
- Header versioning: `Accept: application/vnd.myapi.v1+json`

### Challenge 2: Pagination
Add pagination support:
- `GET /api/products?page=2&size=10`
- Return pagination metadata in response

### Challenge 3: HATEOAS
Add hypermedia links to responses:
```json
{
  "id": 1,
  "name": "Product",
  "_links": {
    "self": "/api/products/1",
    "reviews": "/api/products/1/reviews",
    "category": "/api/categories/5"
  }
}
```

---

## Solutions

Create your solutions in: `src/main/java/com/training/jaxrs/exercises/`

When complete, run the application and test using curl or Postman.

Good luck! 🎯
