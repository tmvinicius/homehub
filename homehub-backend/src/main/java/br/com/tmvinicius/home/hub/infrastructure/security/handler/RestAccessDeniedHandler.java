package br.com.tmvinicius.home.hub.infrastructure.security.handler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;

public class RestAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest req,
                       HttpServletResponse res ,
                       AccessDeniedException ex) throws IOException, ServletException {

        res.setStatus(403);
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write("""
                {"errorCode":"ACCESS_DENIED",
                "errorMessage":"Sem permissão para este recurso",
                "status":403,"path":"%s"}
                """.formatted(req.getRequestURI()));
    }
}
