
package com.scholarsphere.usage.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        // No token: let Spring Security handle authentication
        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7).trim();

        try {
            if (token.isEmpty() || !jwtService.validateToken(token)) {
                SecurityContextHolder.clearContext();
                sendUnauthorized(response, "Invalid or expired JWT token");
                return;
            }

            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                Claims claims = jwtService.extractAllClaims(token);

                String email = claims.getSubject();
                String role = claims.get("role", String.class);
                Object userIdClaim = claims.get("userId");

                // Safely convert user ID claim to Long
                Long userId = null;

                if (userIdClaim instanceof Number) {
                    userId = ((Number) userIdClaim).longValue();
                } else if (userIdClaim instanceof String) {
                    try {
                        userId = Long.parseLong((String) userIdClaim);
                    } catch (NumberFormatException ignored) {
                        // Invalid user ID claim
                    }
                }

                // Validate required JWT claims
                if (email == null || email.isBlank()
                        || role == null
                        || userId == null || userId <= 0
                        || (!role.equals("USER")
                        && !role.equals("ADMIN"))) {

                    SecurityContextHolder.clearContext();
                    sendUnauthorized(response, "Invalid JWT claims");
                    return;
                }

                // Create authenticated user with role
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                List.of(
                                        new SimpleGrantedAuthority("ROLE_" + role)
                                )
                        );

                // Store user ID for UsageController authorization checks
                authentication.setDetails(userId);

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
            }

        } catch (Exception e) {
            SecurityContextHolder.clearContext();
            sendUnauthorized(response, "Invalid or expired JWT token");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void sendUnauthorized(
            HttpServletResponse response,
            String message) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
                "{\"error\":\"" + message + "\"}"
        );
    }
}
