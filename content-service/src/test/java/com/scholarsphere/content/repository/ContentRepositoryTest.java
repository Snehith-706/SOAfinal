
package com.scholarsphere.content.repository;

import com.scholarsphere.content.entity.Content;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ContentRepositoryTest {

    @Autowired
    private ContentRepository contentRepository;

    @Test
    void testSaveContent() {

        Content content = new Content(
                "Java Programming",
                "Book",
                "James Gosling",
                "Java learning material",
                "https://example.com/java"
        );

        Content saved = contentRepository.save(content);

        assertThat(saved.getContentId()).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Java Programming");
        assertThat(saved.getAuthor()).isEqualTo("James Gosling");
    }

    @Test
    void testFindContentById() {

        Content content = contentRepository.save(
                new Content("Spring Boot", "Book", "John", "Spring material",
                        "https://example.com/spring")
        );

        Optional<Content> result =
                contentRepository.findById(content.getContentId());

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Spring Boot");
    }

    @Test
    void testFindAllContents() {

        contentRepository.save(
                new Content("Java", "Book", "Author 1", "Java book", "url1")
        );

        contentRepository.save(
                new Content("Python", "Journal", "Author 2", "Python journal", "url2")
        );

        List<Content> contents = contentRepository.findAll();

        assertThat(contents).hasSize(2);
    }

    @Test
    void testUpdateContent() {

        Content content = contentRepository.save(
                new Content("Old Title", "Book", "Author", "Description", "url")
        );

        content.setTitle("Updated Title");

        Content updated = contentRepository.save(content);

        assertThat(updated.getTitle()).isEqualTo("Updated Title");
    }

    @Test
    void testDeleteContent() {

        Content content = contentRepository.save(
                new Content("Delete Book", "Book", "Author", "Description", "url")
        );

        Long id = content.getContentId();

        contentRepository.deleteById(id);

        assertThat(contentRepository.findById(id)).isEmpty();
    }
}
