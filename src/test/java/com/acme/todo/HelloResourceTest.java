package com.acme.todo;

import io.vidocq.runtime.junit.VidocqApplication;
import io.vidocq.runtime.junit.VidocqResponse;
import io.vidocq.runtime.junit.VidocqTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** {@code @VidocqTest} starts the application for this class and stops it after the last test. */
@VidocqTest
class HelloResourceTest {

    @Test
    void saysHello(VidocqApplication application) {
        VidocqResponse response = application.get("/hello");

        assertEquals(200, response.status(), application.log());
        assertEquals("Hello from Vidocq!", response.body());
    }
}
