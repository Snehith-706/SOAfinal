
package com.scholarsphere.content.controller;

import com.scholarsphere.content.entity.Content;
import com.scholarsphere.content.service.ContentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contents")
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Content> createContent(
            @Valid @RequestBody Content content) {
        return ResponseEntity.ok(
                contentService.createContent(content));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<Content>> getAllContent() {
        return ResponseEntity.ok(
                contentService.getAllContent());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Content> getContentById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                contentService.getContentById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Content> updateContent(
            @PathVariable Long id,
            @Valid @RequestBody Content content) {
        return ResponseEntity.ok(
                contentService.updateContent(id, content));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteContent(
            @PathVariable Long id) {
        contentService.deleteContent(id);
        return ResponseEntity.ok("Content deleted successfully");
    }
}
