
package com.scholarsphere.content.security;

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
import java.util.Locale;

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

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();

            try {
                if (jwtService.validateToken(token)
                        && SecurityContextHolder.getContext()
                        .getAuthentication() == null) {

                    String email = jwtService.extractEmail(token);
                    String role = jwtService.extractRole(token);

                    if (email != null && role != null) {
                        role = role.trim().toUpperCase(Locale.ROOT);

                        if (role.startsWith("ROLE_")) {
                            role = role.substring(5);
                        }

                        if (role.equals("ADMIN") || role.equals("USER")) {
                            var authentication =
                                    new UsernamePasswordAuthenticationToken(
                                            email,
                                            null,
                                            List.of(
                                                new SimpleGrantedAuthority(
                                                        "ROLE_" + role
                                                )
                                            )
                                    );

                            SecurityContextHolder.getContext()
                                    .setAuthentication(authentication);
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("JWT filter error: "
                        + e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }

        // Temporary debugging
        var auth = SecurityContextHolder.getContext()
                .getAuthentication();

        System.out.println("Request: " + request.getMethod()
                + " " + request.getRequestURI());
        System.out.println("Authenticated: "
                + (auth != null && auth.isAuthenticated()));
        System.out.println("Authorities: "
                + (auth == null ? "none" : auth.getAuthorities()));

        filterChain.doFilter(request, response);
    }
}
