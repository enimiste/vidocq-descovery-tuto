package com.acme.todo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import io.vidocq.runtime.junit.VidocqApplication;
import io.vidocq.runtime.junit.VidocqResponse;
import io.vidocq.runtime.junit.VidocqTest;

/** /products is protected by Basic authentication and {@code @RolesAllowed("admin")}. */
@VidocqTest
class ProductResourceTest {

    private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"");

    private static Map<String, String> basic(String user, String password) {
        String token = Base64.getEncoder()
                .encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
        return Map.of("Authorization", "Basic " + token);
    }

    private static Map<String, String> admin() {
        return basic("admin", "admin");
    }

    @Test
    void rejectsAnonymousCaller(VidocqApplication application) {
        VidocqResponse response = application.get("/products");

        assertEquals(401, response.status(), application.log());
    }

    @Test
    void rejectsWrongPassword(VidocqApplication application) {
        VidocqResponse response = application.get("/products", basic("admin", "wrong"));

        assertEquals(401, response.status(), application.log());
    }

    @Test
    void forbidsNonAdminCaller(VidocqApplication application) {
        VidocqResponse response = application.get("/products", basic("user", "user"));

        assertEquals(403, response.status(), application.log());
    }

    @Test
    void forbiddenAnswerHasNoHtmlBody(VidocqApplication application) {
        VidocqResponse response = application.get("/products", basic("user", "user"));

        assertEquals(403, response.status(), application.log());
        assertTrue(response.body() == null || response.body().isBlank(), response.body());
    }

    @Test
    void forbiddenAnswerHasNoBodyOnDelete(VidocqApplication application) {
        VidocqResponse response = application.request("DELETE", "/products/1", basic("user", "user"), null, null);

        assertEquals(403, response.status(), application.log());
        assertTrue(response.body() == null || response.body().isBlank(), response.body());
    }

    @Test
    void errorServletAnswersWithPathCode(VidocqApplication application) {
        VidocqResponse response = application.get("/errors/403");

        assertEquals(403, response.status(), application.log());
        assertTrue(response.body() == null || response.body().isBlank(), response.body());
    }

    @Test
    void errorServletRejectsInvalidCodes(VidocqApplication application) {
        for (String path : new String[] { "/errors/abc", "/errors/999" }) {
            VidocqResponse response = application.get(path);

            assertEquals(404, response.status(), application.log());
            assertTrue(response.body() == null || response.body().isBlank(), response.body());
        }
    }

    @Test
    void unauthorizedAnswerHasNoBodyAndKeepsChallenge(VidocqApplication application) {
        VidocqResponse response = application.get("/products");

        assertEquals(401, response.status(), application.log());
        assertTrue(response.body() == null || response.body().isBlank(), response.body());
        assertTrue(response.header("WWW-Authenticate").isPresent(), response.headers().toString());
    }

    @Test
    void unknownUrlIsNotFoundWithoutBody(VidocqApplication application) {
        VidocqResponse response = application.get("/does-not-exist");

        assertEquals(404, response.status(), application.log());
        assertTrue(response.body() == null || response.body().isBlank(), response.body());
    }

    @Test
    void unsupportedContentTypeIsRejectedWithoutBody(VidocqApplication application) {
        VidocqResponse response = application.request("POST", "/products", admin(), "text/plain", "hello");

        assertEquals(415, response.status(), application.log());
        assertTrue(response.body() == null || response.body().isBlank(), response.body());
    }

    @Test
    void helloStaysPublic(VidocqApplication application) {
        assertEquals(200, application.get("/hello").status(), application.log());
    }

    @Test
    void adminListsProducts(VidocqApplication application) {
        VidocqResponse response = application.get("/products", admin());

        assertEquals(200, response.status(), application.log());
        assertTrue(response.body().contains("Product 1"), response.body());
    }

    @Test
    void adminReadsOneProduct(VidocqApplication application) {
        VidocqResponse response = application.get("/products/1", admin());

        assertEquals(200, response.status(), application.log());
        assertTrue(response.body().contains("Product 1"), response.body());
    }

    @Test
    void unknownProductIsNotFound(VidocqApplication application) {
        assertEquals(404, application.get("/products/unknown", admin()).status(), application.log());
    }

    @Test
    void adminCreatesThenDeletesProduct(VidocqApplication application) {
        String json = "{\"name\":\"Widget\",\"price\":42.5}";

        VidocqResponse created = application.request("POST", "/products", admin(), "application/json", json);
        assertEquals(201, created.status(), application.log());
        assertTrue(created.body().contains("Widget"), created.body());

        Matcher matcher = ID.matcher(created.body());
        assertTrue(matcher.find(), created.body());
        String path = "/products/" + matcher.group(1);

        assertEquals(204, application.request("DELETE", path, admin(), null, null).status(), application.log());
        assertEquals(404, application.get(path, admin()).status(), application.log());
    }

    @Test
    void nonAdminCannotCreate(VidocqApplication application) {
        VidocqResponse response = application.request("POST", "/products", basic("user", "user"),
                "application/json", "{\"name\":\"Nope\",\"price\":1}");

        assertEquals(403, response.status(), application.log());
    }
}
