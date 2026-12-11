package com.acme.todo.security;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Generic error page: {@code /errors/{code}} answers with that HTTP status and no body.
 * Wired from {@code web.xml} with one {@code <error-page>} per status code.
 * Overrides {@code service} because the error dispatch keeps the original HTTP method.
 */
@WebServlet("/errors/*")
public class ErrorStatusServlet extends HttpServlet {

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setStatus(parse(req.getPathInfo()));
    }

    private static int parse(String pathInfo) {
        if (pathInfo != null && pathInfo.length() > 1) {
            try {
                int code = Integer.parseInt(pathInfo.substring(1));
                if (code >= 400 && code <= 599) {
                    return code;
                }
            } catch (NumberFormatException ignored) {
                // falls through to 404
            }
        }
        return HttpServletResponse.SC_NOT_FOUND;
    }
}
