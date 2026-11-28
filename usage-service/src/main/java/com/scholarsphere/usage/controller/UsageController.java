
package com.scholarsphere.usage.controller;

import com.scholarsphere.usage.entity.UsageHistory;
import com.scholarsphere.usage.service.UsageService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/usage")
public class UsageController {

    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    // Record usage
    @PostMapping("/record/{userId}/{contentId}/{duration}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> recordUsage(
            @PathVariable Long userId,
            @PathVariable Long contentId,
            @PathVariable Integer duration,
            Authentication authentication) {

        if (duration == null || duration <= 0) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Duration must be greater than zero"));
        }

        if (userId == null || userId <= 0
                || contentId == null || contentId <= 0) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "User ID and Content ID must be positive"));
        }

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", "Authentication required"));
        }

        Long authenticatedUserId;
        try {
            authenticatedUserId = getAuthenticatedUserId(authentication);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", "User ID missing from authentication"));
        }

        if (!isAdmin(authentication)
                && !authenticatedUserId.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    Map.of("error",
                            "You can record usage only for your own account"));
        }

        UsageHistory history =
                usageService.recordUsage(userId, contentId, duration);

        return ResponseEntity.ok(history);
    }

    // Get usage history for a user
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> getUsageByUser(
            @PathVariable Long userId,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", "Authentication required"));
        }

        if (userId == null || userId <= 0) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "User ID must be positive"));
        }

        Long authenticatedUserId;
        try {
            authenticatedUserId = getAuthenticatedUserId(authentication);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", "User ID missing from authentication"));
        }

        if (!isAdmin(authentication)
                && !authenticatedUserId.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    Map.of("error",
                            "You can access only your own usage history"));
        }

        return ResponseEntity.ok(usageService.getUsageByUser(userId));
    }

    // Get usage history for content - ADMIN only
    @GetMapping("/content/{contentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UsageHistory>> getUsageByContent(
            @PathVariable Long contentId) {

        return ResponseEntity.ok(
                usageService.getUsageByContent(contentId));
    }

    // Get usage history for a user and content
    @GetMapping("/user/{userId}/content/{contentId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> getUsageByUserAndContent(
            @PathVariable Long userId,
            @PathVariable Long contentId,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", "Authentication required"));
        }

        if (userId == null || userId <= 0
                || contentId == null || contentId <= 0) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "User ID and Content ID must be positive"));
        }

        Long authenticatedUserId;
        try {
            authenticatedUserId = getAuthenticatedUserId(authentication);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", "User ID missing from authentication"));
        }

        if (!isAdmin(authentication)
                && !authenticatedUserId.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    Map.of("error",
                            "You can access only your own usage history"));
        }

        return ResponseEntity.ok(
                usageService.getUsageByUserAndContent(userId, contentId));
    }

    // Check whether the current user is an ADMIN
    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

    // Read user ID stored by JwtAuthenticationFilter
    private Long getAuthenticatedUserId(Authentication authentication) {
        Object details = authentication.getDetails();

        if (details instanceof Long) {
            return (Long) details;
        }

        if (details instanceof Integer) {
            return ((Integer) details).longValue();
        }

        if (details instanceof String) {
            try {
                return Long.parseLong((String) details);
            } catch (NumberFormatException ignored) {
                // Invalid user ID
            }
        }

        throw new IllegalStateException(
                "User ID missing from authentication");
    }
}
