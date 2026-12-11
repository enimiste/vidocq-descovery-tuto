package com.acme.todo;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/** JAX-RS entry point: Cassini serves the resources as a servlet of Foy at this path. */
@ApplicationPath("/")
public class TodoApplication extends Application {
}
