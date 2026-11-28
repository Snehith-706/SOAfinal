
package com.scholarsphere.content.controller;

import com.scholarsphere.content.entity.Content;
import com.scholarsphere.content.service.ContentService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ContentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ContentService contentService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateContentAsAdmin() throws Exception {

        Content content = new Content(
                "Java Programming", "Book", "Author",
                "Java book", "https://example.com/java"
        );

        when(contentService.createContent(any(Content.class)))
                .thenReturn(content);

        mockMvc.perform(post("/contents")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "Java Programming",
                        "type": "Book",
                        "author": "Author",
                        "description": "Java book",
                        "resourceUrl": "https://example.com/java"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Programming"));

        verify(contentService).createContent(any(Content.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCreateContentAsUserForbidden() throws Exception {

        mockMvc.perform(post("/contents")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "Java",
                        "type": "Book",
                        "author": "Author"
                    }
                    """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(contentService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetAllContentAsUser() throws Exception {

        when(contentService.getAllContent()).thenReturn(
                List.of(new Content(
                        "Java", "Book", "Author",
                        "Java book", "url"
                ))
        );

        mockMvc.perform(get("/contents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Java"));

        verify(contentService).getAllContent();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllContentAsAdmin() throws Exception {

        when(contentService.getAllContent()).thenReturn(List.of());

        mockMvc.perform(get("/contents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(contentService).getAllContent();
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetContentById() throws Exception {

        when(contentService.getContentById(1L)).thenReturn(
                new Content(
                        "Spring Boot", "Book", "Author",
                        "Spring material", "url"
                )
        );

        mockMvc.perform(get("/contents/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spring Boot"));

        verify(contentService).getContentById(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateContentAsAdmin() throws Exception {

        Content updated = new Content(
                "Updated Java", "Book", "Author",
                "Updated description", "url"
        );

        when(contentService.updateContent(eq(1L), any(Content.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/contents/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "Updated Java",
                        "type": "Book",
                        "author": "Author",
                        "description": "Updated description",
                        "resourceUrl": "url"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Java"));

        verify(contentService).updateContent(eq(1L), any(Content.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUpdateContentAsUserForbidden() throws Exception {

        mockMvc.perform(put("/contents/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "Updated Java",
                        "type": "Book",
                        "author": "Author"
                    }
                    """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(contentService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteContentAsAdmin() throws Exception {

        doNothing().when(contentService).deleteContent(1L);

        mockMvc.perform(delete("/contents/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Content deleted successfully"));

        verify(contentService).deleteContent(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testDeleteContentAsUserForbidden() throws Exception {

        mockMvc.perform(delete("/contents/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(contentService);
    }

    @Test
    void testUnauthenticatedRequestForbidden() throws Exception {

        mockMvc.perform(get("/contents"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(contentService);
    }
}
