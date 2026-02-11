package com.training.jaxrs.application;

import io.swagger.jaxrs.config.BeanConfig;
import io.swagger.jaxrs.listing.ApiListingResource;
import io.swagger.jaxrs.listing.SwaggerSerializers;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.HashSet;
import java.util.Set;

import com.training.jaxrs.resources.UserResource;
import com.training.jaxrs.inheritance.ProductResource;
import com.training.jaxrs.interfaces.DepartmentResource;

/**
 * =============================================================================
 * TOPIC 1: THE APPLICATION PATH
 * =============================================================================
 * 
 * The @ApplicationPath annotation defines the BASE URI for ALL JAX-RS resources.
 * 
 * In this example, @ApplicationPath("/api") means:
 * - All REST endpoints will be prefixed with "/api"
 * - If your server runs on http://localhost:8090
 * - Then all resources are accessible under http://localhost:8090/api/...
 * 
 * EXAMPLE:
 * - A resource with @Path("/users") will be available at: /api/users
 * 
 * WHY USE THIS?
 * - Separates REST API endpoints from other servlets/static content
 * - Provides a clean, versioned API structure (e.g., "/api/v1", "/api/v2")
 * - Makes it easy to apply security filters to all API endpoints
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
    
    public RestApplication() {
        // Configure Swagger
        BeanConfig beanConfig = new BeanConfig();
        beanConfig.setVersion("1.0.0");
        beanConfig.setTitle("JAX-RS Training API");
        beanConfig.setDescription("REST API for JAX-RS Training Project");
        beanConfig.setBasePath("/api");
        beanConfig.setResourcePackage("com.training.jaxrs.resources,com.training.jaxrs.inheritance,com.training.jaxrs.interfaces");
        beanConfig.setScan(true);
    }
    
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();
        
        // Register Swagger resources
        classes.add(ApiListingResource.class);
        classes.add(SwaggerSerializers.class);
        
        // Core resources for training
        classes.add(UserResource.class);         // Topics 1-4: @Path, HTTP methods, Sub-resources
        classes.add(ProductResource.class);      // Topic 5: Inheritance (abstract class)
        classes.add(DepartmentResource.class);   // Topic 5: Inheritance (interface)
        
        
        return classes;
    }
}
