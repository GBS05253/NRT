# JAX-RS Training Project

This project demonstrates core JAX-RS concepts for REST API development in Java. Designed for a focused 2-hour training session covering 5 essential topics.

## Prerequisites

- **Java 1.8** (Java 8)
- **Maven 3.8+**
- A REST client (curl, Postman, or VS Code REST Client extension)

## Project Structure

```
src/main/java/com/training/jaxrs/
├── application/
│   └── RestApplication.java      # @ApplicationPath demo
├── models/
│   ├── User.java                 # User model with Swagger annotations
│   ├── Address.java              # Address model with Swagger annotations
│   └── Order.java                # Order model (for reference)
├── resources/
│   └── UserResource.java         # @Path, HTTP methods, Sub-resource locator
├── subresources/
│   └── AddressResource.java      # Sub-resource class (no class-level @Path)
├── inheritance/
│   ├── BaseResource.java         # Abstract base with inherited methods
│   └── ProductResource.java      # Extends BaseResource, demonstrates override
└── interfaces/
    ├── CrudOperations.java       # Interface with JAX-RS annotations
    └── DepartmentResource.java   # Implements CrudOperations interface
```

## Key Features

- ✅ **Java 8** compatible (javax namespace, not jakarta)
- ✅ **Jersey 2.35** JAX-RS implementation
- ✅ **Jetty 9.4** lightweight embedded server
- ✅ **Swagger 1.6.12** API documentation at `/swagger-ui.html`
- ✅ **19 endpoints** demonstrating all 5 training topics
- ✅ **In-memory data** (no database required)

## Running the Application

### Start the Server

```bash
mvn clean jetty:run
```

The application will start at: **http://localhost:8090**

### Access Swagger UI

Open your browser: **http://localhost:8090/swagger-ui.html**

### Build WAR File

```bash
mvn clean package
```

Output: `target/jaxrs-training-1.0-SNAPSHOT.war`

## API Endpoints (19 Total)

### Base URL: `http://localhost:8090/api`

---

### 1. Users API (`/api/users`) - **5 endpoints + 1 locator**

Demonstrates: @Path, HTTP methods, @PathParam, sub-resource locators

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/users` | Get all users |
| GET | `/users/{id}` | Get user by ID |
| POST | `/users` | Create user |
| PUT | `/users/{id}` | Update user (full replacement) |
| DELETE | `/users/{id}` | Delete user |
| Locator | `/users/{userId}/addresses` | **Sub-resource locator** → AddressResource |

---

### 2. User Addresses API (`/api/users/{userId}/addresses`) - **3 endpoints**

Demonstrates: Sub-resource pattern (no class-level @Path)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/users/{userId}/addresses` | Get all addresses for user |
| GET | `/users/{userId}/addresses/{addressId}` | Get specific address |
| POST | `/users/{userId}/addresses` | Create address for user |

---

### 3. Products API (`/api/products`) - **5 endpoints**

Demonstrates: Abstract class inheritance, method overriding

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/products` | Get all products |
| GET | `/products/{id}` | Get product by ID |
| OPTIONS | `/products` | **Overridden** method from BaseResource |
| GET | `/products/info` | **Inherited** from BaseResource |
| GET | `/products/health` | **Inherited** from BaseResource |

---

### 4. Departments API (`/api/departments`) - **6 endpoints**

Demonstrates: Interface inheritance (CrudOperations)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/departments` | Get all departments |
| GET | `/departments/{id}` | Get department by ID |
| POST | `/departments` | Create department |
| PUT | `/departments/{id}` | Update department |
| DELETE | `/departments/{id}` | Delete department |
| GET | `/departments/search?name=X` | Search by name |

---

## Quick Test Commands

```bash
# Get all users
curl http://localhost:8090/api/users

# Get user by ID
curl http://localhost:8090/api/users/1

# Create a user
curl -X POST http://localhost:8090/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","department":"IT"}'

# Update user
curl -X PUT http://localhost:8090/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice Smith","email":"alice.smith@example.com","department":"Engineering"}'

# Delete user
curl -X DELETE http://localhost:8090/api/users/1

# Get user addresses (Sub-resource)
curl http://localhost:8090/api/users/1/addresses

# Test inherited endpoint (from BaseResource)
curl http://localhost:8090/api/products/health

# Test overridden OPTIONS
curl -X OPTIONS http://localhost:8090/api/products

# Test interface implementation
curl http://localhost:8090/api/departments

# Search departments
curl "http://localhost:8090/api/departments/search?name=Engineering"
```

## Training Topics Covered

### Topic 1: Application Path (@ApplicationPath)
**File:** [RestApplication.java](src/main/java/com/training/jaxrs/application/RestApplication.java)
- Defines base URI `/api` for all endpoints
- Configures Swagger BeanConfig
- Registers resource classes

### Topic 2: The @Path Annotation
**File:** [UserResource.java](src/main/java/com/training/jaxrs/resources/UserResource.java)
- Class-level `@Path("/users")`
- Method-level `@Path("/{id}")`
- Path parameter extraction with `@PathParam`

### Topic 3: HTTP Method Annotations
**Files:** All resource classes
- `@GET` - UserResource, ProductResource, DepartmentResource
- `@POST` - UserResource, AddressResource, DepartmentResource
- `@PUT` - UserResource, DepartmentResource
- `@DELETE` - UserResource, DepartmentResource
- `@OPTIONS` - ProductResource (overridden)

### Topic 4: Sub-Resource Locators
**Files:** 
- [UserResource.java](src/main/java/com/training/jaxrs/resources/UserResource.java) - Contains locator method
- [AddressResource.java](src/main/java/com/training/jaxrs/subresources/AddressResource.java) - Sub-resource class
- Method with `@Path` but NO HTTP annotation returns another resource
- Context (userId) passed to sub-resource constructor

### Topic 5: Annotation Inheritance and Overriding
**Files:**
- [BaseResource.java](src/main/java/com/training/jaxrs/inheritance/BaseResource.java) - Abstract base class
- [ProductResource.java](src/main/java/com/training/jaxrs/inheritance/ProductResource.java) - Extends BaseResource
- [CrudOperations.java](src/main/java/com/training/jaxrs/interfaces/CrudOperations.java) - Interface with annotations
- [DepartmentResource.java](src/main/java/com/training/jaxrs/interfaces/DepartmentResource.java) - Implements interface
- Demonstrates which annotations are inherited and override rules

## Documentation

- **[JAX-RS-Training-Guide.md](JAX-RS-Training-Guide.md)** - Complete training guide with detailed explanations
- **[EXERCISES.md](EXERCISES.md)** - Hands-on exercises to practice concepts

## Technology Stack

| Component | Version | Purpose |
|-----------|---------|---------|
| Java | 1.8 | Base language |
| Jersey | 2.35 | JAX-RS implementation |
| Jetty | 9.4.53.v20231009 | Embedded server |
| JAX-RS API | 2.1.1 | javax.ws.rs namespace |
| Swagger | 1.6.12 | API documentation |
| Jackson | (via Jersey) | JSON serialization |
| Maven | 3.8+ | Build tool |

## Notes

- **Port:** 8090 (configured in pom.xml)
- **Context Path:** `/api` (from @ApplicationPath)
- **Data Storage:** In-memory (resets on restart)
- **Java Namespace:** `javax.ws.rs` (not `jakarta.ws.rs`)
- **Streamlined for Training:** 19 focused endpoints covering 5 core topics in 2 hours

## Troubleshooting

### Port Already in Use
Change port in [pom.xml](pom.xml):
```xml
<jetty.http.port>8091</jetty.http.port>
```

### Build Fails
```bash
mvn clean install -U
```

### Server Won't Start
Check Java version:
```bash
java -version  # Should be 1.8.x
```

---

**Happy Learning!** 🚀

For questions or issues, refer to the training guide or exercises documentation.
