package com.acme.todo.product;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
@Path("/products")
@Produces("application/json")
@Consumes("application/json")
public class ProductResource {

    private static Map<String, Product> productsStore = new ConcurrentHashMap<>(Map.of(
            "1", new Product("1", "Product 1", 10.0),
            "2", new Product("2", "Product 2", 20.0),
            "3", new Product("3", "Product 3", 30.0)));

    @GET
    public List<Product> list() {
        return productsStore.values().stream().toList();
    }

    @GET
    @Path("/{productId}")
    public Response get(@PathParam("productId") String productId) {
        Product product = productsStore.get(productId);
        if (product == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(product).build();
    }

    @POST
    public Response create(CreateProductRequest createProductRequest) {
        String productId = String.valueOf(productsStore.size() + 1);
        Product product = new Product(productId, createProductRequest.name(), createProductRequest.price());
        productsStore.put(productId, product);
        return Response.status(Response.Status.CREATED).entity(product).build();
    }

    @DELETE
    @Path("/{productId}")
    public Response delete(@PathParam("productId") String productId) {
        Product removedProduct = productsStore.remove(productId);
        if (removedProduct == null) {
            return Response.status(Response.Status.NOT_FOUND).build(); 
        }
        return Response.noContent().build();
    }

}
