package com.example.monitoring.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;

@Component
public class Filter extends OncePerRequestFilter {

    private static final String HDR_ID = "Id";
    private static final String HDR_ROLE = "Role";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws IOException, ServletException {

        String uri = request.getRequestURI();

        if (uri.startsWith("/api/monitoring/swagger")
                || uri.startsWith("/api/monitoring/v3/api-docs")) {
            chain.doFilter(request, response);
            return;
        }

        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            chain.doFilter(request, response);
            return;
        }

        String idStr = trimOrNull(request.getHeader(HDR_ID));
        String roleStr = trimOrNull(request.getHeader(HDR_ROLE));

        if (idStr == null || roleStr == null) {
            unauthorized(response, "Missing Id or Role headers");
            return;
        }

        final UUID id;
        try {
            id = UUID.fromString(idStr);
        } catch (IllegalArgumentException ex) {
            unauthorized(response, "Invalid Id (UUID required)");
            return;
        }

        String[] roles = Stream.of(roleStr.split(","))
                .map(String::trim)
                .map(r -> r.toUpperCase(Locale.ROOT).replaceFirst("^ROLE_", ""))
                .toArray(String[]::new);

        String[] authorities = Arrays.stream(roles)
                .map(r -> "ROLE_" + r)
                .toArray(String[]::new);

        var principal = new PrincipalInfo(id, roles[0]);
        var auth = new UsernamePasswordAuthenticationToken(
                principal, null, AuthorityUtils.createAuthorityList(authorities)
        );

        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(auth);

        chain.doFilter(request, response);
    }

    private static String trimOrNull(String v) { return v == null ? null : v.trim(); }

    private static void unauthorized(HttpServletResponse resp, String msg) throws IOException {
        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        resp.setContentType("application/json");
        resp.getWriter().write("{\"error\":\"" + msg + "\"}");
    }
}
