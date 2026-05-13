package com.winwintest.data.security;

import io.micrometer.common.util.StringUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Slf4j
@Component
@Order(0)
public class InternalTokenAuthFilter extends OncePerRequestFilter {

    private final String expectedToken;

    public InternalTokenAuthFilter(@Value("${internal.token}") String expectedToken) {
        this.expectedToken = expectedToken;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
			throws IOException, ServletException {

        if (!HttpMethod.POST.name().equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        String uri = request.getRequestURI();
        log.info("Checking X-Internal-Token");
        String header = request.getHeader("X-Internal-Token");

        if (StringUtils.isBlank(header) || !expectedToken.equals(header)) {
            log.warn("Missing or invalid X-Internal-Token for URI: {}", uri);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"error\":\"Unauthorized - X-Internal-Token required\"}");
        }

        log.info("Token validated successfully, proceeding to controller");
        filterChain.doFilter(request, response);
    }
}
