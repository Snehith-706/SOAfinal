
package com.scholarsphere.content.service;

import com.scholarsphere.content.entity.Content;
import com.scholarsphere.content.repository.ContentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContentServiceTest {

    @Mock
    private ContentRepository contentRepository;

    @InjectMocks
    private ContentService contentService;

    // 1. Test creating content
    @Test
    void testCreateContent() {

        Content content = new Content();
        content.setTitle("Java Programming");
        content.setType("BOOK");
        content.setAuthor("James");

        when(contentRepository.save(any(Content.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Content result = contentService.createContent(content);

        assertThat(result).isNotNull();
        assertThat(result.getContentId()).isNull();
        assertThat(result.getTitle()).isEqualTo("Java Programming");

        verify(contentRepository).save(content);
    }

    // 2. Test retrieving all content
    @Test
    void testGetAllContent() {

        Content content = new Content();
        content.setTitle("Java Programming");

        when(contentRepository.findAll())
                .thenReturn(List.of(content));

        List<Content> result =
                contentService.getAllContent();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle())
                .isEqualTo("Java Programming");

        verify(contentRepository).findAll();
    }

    // 3. Test retrieving content by ID
    @Test
    void testGetContentById() {

        Content content = new Content();
        content.setTitle("Spring Boot");

        when(contentRepository.findById(1L))
                .thenReturn(Optional.of(content));

        Content result =
                contentService.getContentById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Spring Boot");
    }

    // 4. Test content not found
    @Test
    void testGetContentByIdNotFound() {

        when(contentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                contentService.getContentById(99L))
                .isInstanceOf(
                        org.springframework.web.server.ResponseStatusException.class)
                .hasMessageContaining("Content not found with ID: 99");
    }

    // 5. Test updating content
    @Test
    void testUpdateContent() {

        Content existing = new Content();
        existing.setTitle("Old Title");
        existing.setType("BOOK");
        existing.setAuthor("Old Author");
        existing.setDescription("Old Description");
        existing.setResourceUrl("old.pdf");

        Content updated = new Content();
        updated.setTitle("New Title");
        updated.setType("JOURNAL");
        updated.setAuthor("New Author");
        updated.setDescription("New Description");
        updated.setResourceUrl("new.pdf");

        when(contentRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(contentRepository.save(existing))
                .thenReturn(existing);

        Content result =
                contentService.updateContent(1L, updated);

        assertThat(result.getTitle()).isEqualTo("New Title");
        assertThat(result.getType()).isEqualTo("JOURNAL");
        assertThat(result.getAuthor()).isEqualTo("New Author");
        assertThat(result.getDescription())
                .isEqualTo("New Description");
        assertThat(result.getResourceUrl()).isEqualTo("new.pdf");

        verify(contentRepository).save(existing);
    }

    // 6. Test deleting content
    @Test
    void testDeleteContent() {

        Content content = new Content();
        content.setTitle("Delete Book");

        when(contentRepository.findById(1L))
                .thenReturn(Optional.of(content));

        doNothing().when(contentRepository).delete(content);

        contentService.deleteContent(1L);

        verify(contentRepository).delete(content);
    }

    // 7. Test deleting nonexistent content
    @Test
    void testDeleteContentNotFound() {

        when(contentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                contentService.deleteContent(99L))
                .isInstanceOf(
                        org.springframework.web.server.ResponseStatusException.class);

        verify(contentRepository, never()).delete(any());
    }
}
