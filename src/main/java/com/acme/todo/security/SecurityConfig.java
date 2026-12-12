package com.acme.todo.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.authentication.mechanism.http.BasicAuthenticationMechanismDefinition;
import jakarta.security.enterprise.identitystore.InMemoryIdentityStoreDefinition;
import static jakarta.security.enterprise.identitystore.InMemoryIdentityStoreDefinition.Credentials;;

@ApplicationScoped
@BasicAuthenticationMechanismDefinition(realmName = "todo")
@InMemoryIdentityStoreDefinition({
        @Credentials(callerName = "admin", password = "admin", groups = { "admin" }),
        @Credentials(callerName = "user", password = "user", groups = { "user" })
})
public class SecurityConfig {

}
