
package com.scholarsphere.content.service;

import com.scholarsphere.content.entity.Content;
import com.scholarsphere.content.repository.ContentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ContentService {

    private final ContentRepository contentRepository;

    public ContentService(ContentRepository contentRepository) {
        this.contentRepository = contentRepository;
    }

    // Create new content
    public Content createContent(Content content) {
        content.setContentId(null);
        return contentRepository.save(content);
    }

    // Get all content
    public List<Content> getAllContent() {
        return contentRepository.findAll();
    }

    // Get content by ID
    public Content getContentById(Long contentId) {
        return contentRepository.findById(contentId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Content not found with ID: " + contentId
                        ));
    }

    // Update existing content
    public Content updateContent(Long contentId, Content updatedContent) {
        Content existingContent = getContentById(contentId);

        existingContent.setTitle(updatedContent.getTitle());
        existingContent.setType(updatedContent.getType());
        existingContent.setAuthor(updatedContent.getAuthor());
        existingContent.setDescription(updatedContent.getDescription());
        existingContent.setResourceUrl(updatedContent.getResourceUrl());

        return contentRepository.save(existingContent);
    }

    // Delete content
    public void deleteContent(Long contentId) {
        Content existingContent = getContentById(contentId);
        contentRepository.delete(existingContent);
    }
}
